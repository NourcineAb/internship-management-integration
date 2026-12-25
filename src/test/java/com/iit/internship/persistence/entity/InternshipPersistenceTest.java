package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.DeliverableType;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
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
import com.iit.internship.repository.DeliverableRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStatusHistoryRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class InternshipPersistenceTest extends AbstractPersistenceIntegrationTest {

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
    private IndustrialSupervisorRepository industrialSupervisorRepository;

    @Autowired
    private ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    private DeliverableRepository deliverableRepository;

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private InternshipStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void internshipIsPersistedWithAllFieldsAndAssociations() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("intp-student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-INTP-001"));

        Company company = companyRepository.save(PersistenceFixtures.company("REG-INTP-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("intp-teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                PersistenceFixtures.supervision(student, teacher, 2026));

        User industrialUser = userRepository.save(PersistenceFixtures.user("intp-industrial1", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = industrialSupervisorRepository.save(
                PersistenceFixtures.industrial("Intp Supervisor", company, industrialUser));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship = PersistenceFixtures.internship(
                "Intp Stage", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.DRAFT);
        internship.setDescription("Full graph internship");
        internship.setSupervision(supervision);
        internship.setIndustrialSupervisor(supervisor);
        internshipRepository.save(internship);

        // when - flush so the INSERT runs and the @CreationTimestamp generator fires
        internshipRepository.flush();
        Internship found = internshipRepository.findById(internship.getId()).orElseThrow();

        // then
        assertThat(found.getTitle()).isEqualTo("Intp Stage");
        assertThat(found.getDescription()).isEqualTo("Full graph internship");
        assertThat(found.getStartDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(found.getEndDate()).isEqualTo(LocalDate.of(2026, 6, 30));
        assertThat(found.getStatus()).isEqualTo(InternshipStatus.DRAFT);
        assertThat(found.getType()).isEqualTo(InternshipType.PFE);
        assertThat(found.getLocation()).isEqualTo(InternshipLocation.COMPANY);
        assertThat(found.getStudent()).isSameAs(student);
        assertThat(found.getCompany()).isSameAs(company);
        assertThat(found.getStudentSpecialtyAssignment()).isSameAs(assignment);
        assertThat(found.getSupervision()).isSameAs(supervision);
        assertThat(found.getIndustrialSupervisor()).isSameAs(supervisor);
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void internshipExposesChildCollections() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("intp-student2", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-INTP-002"));

        Company company = companyRepository.save(PersistenceFixtures.company("REG-INTP-002"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("intp-teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "Math"));

        User submittedBy = userRepository.save(PersistenceFixtures.user("intp-student2-sub", Role.STUDENT));
        Internship internship = new Internship(
                "Intp Collections", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, company, InternshipType.PFA, InternshipLocation.COMPANY);
        internship.setStatus(InternshipStatus.IN_PROGRESS);
        internship = internshipRepository.save(internship);

        ProgressSubmission submission = progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.MIDTERM, 1, ProgressStatus.SUBMITTED, submittedBy));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Midterm Report"));
        meetingRepository.save(PersistenceFixtures.meeting(internship, teacher, 45));
        statusHistoryRepository.save(new InternshipStatusHistory(
                internship, InternshipStatus.DRAFT, InternshipStatus.IN_PROGRESS,
                InternshipStatusChangeType.START, "Started", submittedBy));

        // when
        flushAndClear();
        Internship refreshed = internshipRepository.findById(internship.getId()).orElseThrow();

        // then
        assertThat(refreshed.getProgressSubmissions()).hasSize(1);
        assertThat(refreshed.getProgressSubmissions().get(0).getStage()).isEqualTo(ProgressStage.MIDTERM);
        assertThat(refreshed.getDeliverables()).hasSize(1);
        assertThat(refreshed.getDeliverables().get(0).getProgressSubmission().getId()).isEqualTo(submission.getId());
        assertThat(refreshed.getMeetings()).hasSize(1);
        assertThat(refreshed.getMeetings().get(0).getDurationMinutes()).isEqualTo(45);
        assertThat(refreshed.getStatusHistories()).hasSize(1);
        assertThat(refreshed.getStatusHistories().get(0).getEventType()).isEqualTo(InternshipStatusChangeType.START);
    }

    @Test
    void internshipDatesRespectStartDateConstraint() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("intp-student3", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-INTP-003"));

        Company company = companyRepository.save(PersistenceFixtures.company("REG-INTP-003"));

        Internship internship = new Internship(
                "Inverted Dates", LocalDate.of(2026, 6, 30), LocalDate.of(2026, 1, 15),
                student, company, InternshipType.PFE, InternshipLocation.COMPANY);
        internship.setStatus(InternshipStatus.DRAFT);

        // when/then - end_date >= start_date is a database check constraint
        assertThrows(DataIntegrityViolationException.class, () -> {
            internshipRepository.save(internship);
            internshipRepository.flush();
        });
    }
}
