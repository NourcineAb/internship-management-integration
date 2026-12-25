package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.DeliverableType;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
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
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class DeliverableRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private DeliverableRepository deliverableRepository;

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
    private ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByInternshipIdReturnsDeliverables() {
        // given
        Internship internship = buildInternship("dlr-student", "STU-DLR-001", "REG-DLR-001", "dlr-teacher");
        ProgressSubmission submission = buildSubmission(internship);
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.CONTRACT, "Contract"));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Report"));

        // when
        var found = deliverableRepository.findByInternshipId(internship.getId());

        // then
        assertThat(found).hasSize(2);
    }

    @Test
    void findByInternshipIdAndTypeFiltersByType() {
        // given
        Internship internship = buildInternship("dlr-student2", "STU-DLR-002", "REG-DLR-002", "dlr-teacher2");
        ProgressSubmission submission = buildSubmission(internship);
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.CONTRACT, "Contract"));
        Deliverable report = deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Report"));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Report 2"));

        // when
        var found = deliverableRepository.findByInternshipIdAndType(internship.getId(), DeliverableType.REPORT);

        // then
        assertThat(found).hasSize(2);
        assertThat(found).allMatch(d -> d.getType() == DeliverableType.REPORT);
        assertThat(found).extracting(Deliverable::getId).contains(report.getId());
    }

    @Test
    void findByProgressSubmissionIdReturnsDeliverables() {
        // given
        Internship internship = buildInternship("dlr-student3", "STU-DLR-003", "REG-DLR-003", "dlr-teacher3");
        ProgressSubmission submission = buildSubmission(internship);
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Report"));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.TIMESHEET, "Timesheet"));

        // when
        var found = deliverableRepository.findByProgressSubmissionId(submission.getId());

        // then
        assertThat(found).hasSize(2);
        assertThat(found).allMatch(d -> d.getProgressSubmission().getId().equals(submission.getId()));
    }

    private ProgressSubmission buildSubmission(Internship internship) {
        User submitter = userRepository.save(PersistenceFixtures.user("dlr-submitter-" + internship.getId(), Role.STUDENT));
        return progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submitter));
    }

    private Internship buildInternship(String studentKey, String studentNumber,
            String registrationNumber, String teacherKey) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(teacherKey, Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        supervisionAssignmentRepository.save(PersistenceFixtures.supervision(student, teacher, 2026));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, java.time.LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        return internshipRepository.save(PersistenceFixtures.internship(
                "DLR Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
    }
}
