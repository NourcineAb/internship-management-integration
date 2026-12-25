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
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class ProgressSubmissionPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private ProgressSubmissionRepository progressSubmissionRepository;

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
    void submissionIsPersistedWithAllFields() {
        // given
        User submittedBy = userRepository.save(PersistenceFixtures.user("psp-submitter", Role.STUDENT));
        InternshipContext ctx = buildContext("psp-student", "STU-PS-001", "REG-PS-001", "psp-teacher1");

        ProgressSubmission submission = PersistenceFixtures.submission(
                ctx.internship(), ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy);
        submission.setDecidedBy(ctx.teacher());
        submission.setValidatorComment("Good progress");
        submission.setDecidedAt(Instant.parse("2026-03-05T09:00:00Z"));
        progressSubmissionRepository.save(submission);
        progressSubmissionRepository.flush();

        // when
        ProgressSubmission found = progressSubmissionRepository.findById(submission.getId()).orElseThrow();

        // then
        assertThat(found.getInternship()).isSameAs(ctx.internship());
        assertThat(found.getStage()).isEqualTo(ProgressStage.INITIAL);
        assertThat(found.getAttemptNumber()).isEqualTo(1);
        assertThat(found.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
        assertThat(found.getSummary()).isEqualTo("Summary 1");
        assertThat(found.getProgressPercentage()).isEqualTo(50);
        assertThat(found.getReportedAt()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(found.getSubmittedAt()).isEqualTo(Instant.parse("2026-03-01T10:00:00Z"));
        assertThat(found.getSubmittedBy()).isSameAs(submittedBy);
        assertThat(found.getDecidedBy()).isSameAs(ctx.teacher());
        assertThat(found.getDecidedAt()).isEqualTo(Instant.parse("2026-03-05T09:00:00Z"));
        assertThat(found.getValidatorComment()).isEqualTo("Good progress");
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void uniqueConstraintOnInternshipStageAndAttempt() {
        // given
        User submittedBy = userRepository.save(PersistenceFixtures.user("psp-submitter2", Role.STUDENT));
        InternshipContext ctx = buildContext("psp-student2", "STU-PS-002", "REG-PS-002", "psp-teacher2");

        progressSubmissionRepository.save(PersistenceFixtures.submission(
                ctx.internship(), ProgressStage.FINAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        ProgressSubmission duplicate = PersistenceFixtures.submission(
                ctx.internship(), ProgressStage.FINAL, 1, ProgressStatus.SUBMITTED, submittedBy);

        // when/then - (internship_id, stage, attempt_number) is a database unique constraint
        assertThrows(DataIntegrityViolationException.class, () -> {
            progressSubmissionRepository.save(duplicate);
            progressSubmissionRepository.flush();
        });
    }

    @Test
    void resubmissionInsertsNewAttemptRows() {
        // given
        User submittedBy = userRepository.save(PersistenceFixtures.user("psp-submitter3", Role.STUDENT));
        InternshipContext ctx = buildContext("psp-student3", "STU-PS-003", "REG-PS-003", "psp-teacher3");

        progressSubmissionRepository.save(PersistenceFixtures.submission(
                ctx.internship(), ProgressStage.MIDTERM, 1, ProgressStatus.REJECTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                ctx.internship(), ProgressStage.MIDTERM, 2, ProgressStatus.SUBMITTED, submittedBy));

        // when
        long count = progressSubmissionRepository.countByInternshipIdAndStage(
                ctx.internship().getId(), ProgressStage.MIDTERM);
        var latest = progressSubmissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                ctx.internship().getId(), ProgressStage.MIDTERM).orElseThrow();

        // then - append-only: the rejection attempt stays, the new attempt is a new row
        assertThat(count).isEqualTo(2);
        assertThat(latest.getAttemptNumber()).isEqualTo(2);
        assertThat(latest.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
    }

    private InternshipContext buildContext(String studentKey, String studentNumber,
            String registrationNumber, String teacherKey) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));

        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));

        User teacherUser = userRepository.save(PersistenceFixtures.user(teacherKey, Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                PersistenceFixtures.supervision(student, teacher, 2026));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship = internshipRepository.save(PersistenceFixtures.internship(
                "PS Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
        return new InternshipContext(internship, teacher);
    }

    private record InternshipContext(Internship internship, Teacher teacher) {
    }
}
