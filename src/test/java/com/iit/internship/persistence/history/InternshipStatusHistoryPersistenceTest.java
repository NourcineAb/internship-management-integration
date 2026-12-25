package com.iit.internship.persistence.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStatusHistoryRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class InternshipStatusHistoryPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private InternshipStatusHistoryRepository historyRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void historyIsPersistedWithAllFields() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User companyUser = userRepository.save(PersistenceFixtures.user("company1", Role.INDUSTRIAL_SUPERVISOR));
        Company company = companyRepository.save(PersistenceFixtures.company("REG-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship = internshipRepository.save(PersistenceFixtures.internship(
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        User actor = userRepository.save(PersistenceFixtures.user("actor1", Role.SUPERVISOR_TEACHER));

        // when
        InternshipStatusHistory history = historyRepository.save(new InternshipStatusHistory(
                internship,
                InternshipStatus.DRAFT,
                InternshipStatus.VALIDATED,
                InternshipStatusChangeType.VALIDATE,
                "Reason for validation",
                actor));
        historyRepository.flush();

        // then
        assertThat(history.getId()).isNotNull();
        assertThat(history.getInternship()).isSameAs(internship);
        assertThat(history.getFromStatus()).isEqualTo(InternshipStatus.DRAFT);
        assertThat(history.getToStatus()).isEqualTo(InternshipStatus.VALIDATED);
        assertThat(history.getEventType()).isEqualTo(InternshipStatusChangeType.VALIDATE);
        assertThat(history.getReason()).isEqualTo("Reason for validation");
        assertThat(history.getActor()).isSameAs(actor);
        assertThat(history.getOccurredAt()).isNotNull();

        // fetch and verify
        InternshipStatusHistory found = historyRepository.findById(history.getId()).orElseThrow();
        assertThat(found).isSameAs(history);
    }

    @Test
    void historyQueriesByInternshipAndEventType() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student2", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-002"));

        User companyUser = userRepository.save(PersistenceFixtures.user("company2", Role.INDUSTRIAL_SUPERVISOR));
        Company company = companyRepository.save(PersistenceFixtures.company("REG-002"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "Math"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("MATH"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship = internshipRepository.save(PersistenceFixtures.internship(
                "Stage Math", student, company, assignment, InternshipType.PFA, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User actor = userRepository.save(PersistenceFixtures.user("actor2", Role.SUPERVISOR_TEACHER));

        // create multiple history entries
        historyRepository.save(new InternshipStatusHistory(
                internship,
                InternshipStatus.DRAFT,
                InternshipStatus.VALIDATED,
                InternshipStatusChangeType.VALIDATE,
                "Validated",
                actor));

        historyRepository.save(new InternshipStatusHistory(
                internship,
                InternshipStatus.VALIDATED,
                InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START,
                "Started",
                actor));

        // when
        var byInternship = historyRepository.findByInternshipId(internship.getId());
        var byEventType = historyRepository.findByInternshipIdAndEventType(internship.getId(), InternshipStatusChangeType.VALIDATE);
        var ordered = historyRepository.findByInternshipIdOrderByOccurredAtDesc(internship.getId());

        // then
        assertThat(byInternship).hasSize(2);
        assertThat(byEventType).hasSize(1);
        assertThat(byEventType.get(0).getEventType()).isEqualTo(InternshipStatusChangeType.VALIDATE);
        assertThat(ordered).hasSize(2);
        assertThat(ordered.get(0).getOccurredAt()).isAfterOrEqualTo(ordered.get(1).getOccurredAt());
    }
}