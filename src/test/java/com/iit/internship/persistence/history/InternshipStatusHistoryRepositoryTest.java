package com.iit.internship.persistence.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;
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
class InternshipStatusHistoryRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private InternshipStatusHistoryRepository statusHistoryRepository;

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
    void findByInternshipIdReturnsHistory() {
        // given
        Internship internship = buildInternship("histr-student", "STU-HISTR-001", "REG-HISTR-001");
        User actor = userRepository.save(PersistenceFixtures.user("histr-actor", Role.SUPERVISOR_TEACHER));
        statusHistoryRepository.save(history(internship, InternshipStatus.DRAFT, InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START, actor, Instant.parse("2026-02-01T09:00:00Z")));
        statusHistoryRepository.save(history(internship, InternshipStatus.IN_PROGRESS, InternshipStatus.VALIDATED,
                InternshipStatusChangeType.COMPLETE, actor, Instant.parse("2026-05-01T09:00:00Z")));

        // when
        var found = statusHistoryRepository.findByInternshipId(internship.getId());

        // then
        assertThat(found).hasSize(2);
    }

    @Test
    void findByInternshipIdOrderByOccurredAtDescReturnsLatestFirst() {
        // given
        Internship internship = buildInternship("histr-student2", "STU-HISTR-002", "REG-HISTR-002");
        User actor = userRepository.save(PersistenceFixtures.user("histr-actor2", Role.SUPERVISOR_TEACHER));
        statusHistoryRepository.save(history(internship, null, InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START, actor, Instant.parse("2026-02-01T09:00:00Z")));
        statusHistoryRepository.save(history(internship, InternshipStatus.IN_PROGRESS, InternshipStatus.VALIDATED,
                InternshipStatusChangeType.COMPLETE, actor, Instant.parse("2026-05-01T09:00:00Z")));

        // when
        var ordered = statusHistoryRepository.findByInternshipIdOrderByOccurredAtDesc(internship.getId());

        // then
        assertThat(ordered).hasSize(2);
        assertThat(ordered.get(0).getEventType()).isEqualTo(InternshipStatusChangeType.COMPLETE);
        assertThat(ordered.get(1).getEventType()).isEqualTo(InternshipStatusChangeType.START);
    }

    @Test
    void findByInternshipIdAndEventTypeFiltersByEventType() {
        // given
        Internship internship = buildInternship("histr-student3", "STU-HISTR-003", "REG-HISTR-003");
        User actor = userRepository.save(PersistenceFixtures.user("histr-actor3", Role.SUPERVISOR_TEACHER));
        statusHistoryRepository.save(history(internship, null, InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START, actor, Instant.parse("2026-02-01T09:00:00Z")));
        statusHistoryRepository.save(history(internship, null, InternshipStatus.CANCELLED,
                InternshipStatusChangeType.REJECT, actor, Instant.parse("2026-02-15T09:00:00Z")));
        statusHistoryRepository.save(history(internship, null, InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START, actor, Instant.parse("2026-03-01T09:00:00Z")));

        // when
        var starts = statusHistoryRepository.findByInternshipIdAndEventType(
                internship.getId(), InternshipStatusChangeType.START);

        // then
        assertThat(starts).hasSize(2);
        assertThat(starts).allMatch(h -> h.getEventType() == InternshipStatusChangeType.START);
    }

    private InternshipStatusHistory history(Internship internship, InternshipStatus from,
            InternshipStatus to, InternshipStatusChangeType type, User actor, Instant occurredAt) {
        InternshipStatusHistory record = new InternshipStatusHistory(
                internship, from, to, type, "audit", actor);
        record.setOccurredAt(occurredAt);
        return record;
    }

    private Internship buildInternship(String studentKey, String studentNumber, String registrationNumber) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(studentKey + "-sup", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        supervisionAssignmentRepository.save(PersistenceFixtures.supervision(student, teacher, 2026));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, java.time.LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        return internshipRepository.save(PersistenceFixtures.internship(
                "HISTR Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
    }
}
