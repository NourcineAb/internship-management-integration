package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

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
class DeliverablePersistenceTest extends AbstractPersistenceIntegrationTest {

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
    void deliverableIsPersistedWithAllFields() {
        // given
        Internship internship = buildInternship("dlp-student", "STU-DLP-001", "REG-DLP-001", "dlp-teacher");
        User submitter = userRepository.save(PersistenceFixtures.user("dlp-submitter", Role.STUDENT));
        ProgressSubmission submission = progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submitter));

        Deliverable deliverable = PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Initial Report");
        deliverable.setSubmittedAt(Instant.parse("2026-03-01T10:00:00Z"));
        deliverable.setNotes("First draft");

        // when
        Deliverable found = deliverableRepository.save(deliverable);
        found = deliverableRepository.findById(found.getId()).orElseThrow();

        // then
        assertThat(found.getInternship().getId()).isEqualTo(internship.getId());
        assertThat(found.getProgressSubmission().getId()).isEqualTo(submission.getId());
        assertThat(found.getType()).isEqualTo(DeliverableType.REPORT);
        assertThat(found.getTitle()).isEqualTo("Initial Report");
        assertThat(found.getUrl()).isEqualTo("https://persistence.test/Initial-Report");
        assertThat(found.getSubmittedAt()).isEqualTo(Instant.parse("2026-03-01T10:00:00Z"));
        assertThat(found.getNotes()).isEqualTo("First draft");
    }

    @Test
    void internshipsGroupTheirDeliverablesByType() {
        // given
        Internship internship = buildInternship("dlp-student2", "STU-DLP-002", "REG-DLP-002", "dlp-teacher2");
        User submitter = userRepository.save(PersistenceFixtures.user("dlp-submitter2", Role.STUDENT));
        ProgressSubmission submission = progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submitter));

        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.CONTRACT, "Contract"));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Report"));
        deliverableRepository.save(PersistenceFixtures.deliverable(
                internship, submission, DeliverableType.REPORT, "Second Report"));

        // when
        var reports = deliverableRepository.findByInternshipIdAndType(
                internship.getId(), DeliverableType.REPORT);
        var all = deliverableRepository.findByInternshipId(internship.getId());

        // then
        assertThat(reports).hasSize(2);
        assertThat(all).hasSize(3);
    }

    private Internship buildInternship(String studentKey, String studentNumber,
            String registrationNumber, String teacherKey) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(teacherKey, Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        supervisionAssignmentRepository.save(
                PersistenceFixtures.supervision(student, teacher, 2026));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, java.time.LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        return internshipRepository.save(PersistenceFixtures.internship(
                "DLP Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
    }
}
