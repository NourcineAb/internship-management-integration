package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
class ProgressSubmissionRepositoryTest extends AbstractPersistenceIntegrationTest {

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
    void findByInternshipIdAndStageOrderByAttemptNumberAscReturnsSubmissions() {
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
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User submittedBy = userRepository.save(PersistenceFixtures.user("student1-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 2, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.MIDTERM, 1, ProgressStatus.SUBMITTED, submittedBy));

        // when
        List<ProgressSubmission> found = progressSubmissionRepository.findByInternshipIdAndStageOrderByAttemptNumberAsc(
                internship.getId(), ProgressStage.INITIAL);

        // then
        assertThat(found).hasSize(2);
        assertThat(found).extracting(sub -> sub.getAttemptNumber()).containsExactly(1, 2);
    }

    @Test
    void findFirstByInternshipIdAndStageOrderByAttemptNumberDescReturnsLatestAttempt() {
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
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User submittedBy = userRepository.save(PersistenceFixtures.user("student1-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 2, ProgressStatus.REJECTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 3, ProgressStatus.SUBMITTED, submittedBy));

        // when
        var found = progressSubmissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                internship.getId(), ProgressStage.INITIAL);

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getAttemptNumber()).isEqualTo(3);
        assertThat(found.get().getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
    }

    @Test
    void findByInternshipIdAndStageAndAttemptNumberReturnsExactAttempt() {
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
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User submittedBy = userRepository.save(PersistenceFixtures.user("student1-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));

        // when
        var found = progressSubmissionRepository.findByInternshipIdAndStageAndAttemptNumber(
                internship.getId(), ProgressStage.INITIAL, 1);

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getAttemptNumber()).isEqualTo(1);
        assertThat(found.get().getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
    }

    @Test
    void countByInternshipIdAndStageCountsAttempts() {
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
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User submittedBy = userRepository.save(PersistenceFixtures.user("student1-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 2, ProgressStatus.REJECTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.MIDTERM, 1, ProgressStatus.SUBMITTED, submittedBy));

        // when
        long count = progressSubmissionRepository.countByInternshipIdAndStage(internship.getId(), ProgressStage.INITIAL);

        // then
        assertThat(count).isEqualTo(2);
    }

    @Test
    void findByInternshipIdReturnsAllSubmissions() {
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
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));

        User submittedBy = userRepository.save(PersistenceFixtures.user("student1-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.MIDTERM, 1, ProgressStatus.SUBMITTED, submittedBy));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.FINAL, 1, ProgressStatus.SUBMITTED, submittedBy));

        // when
        List<ProgressSubmission> found = progressSubmissionRepository.findByInternshipId(internship.getId());

        // then
        assertThat(found).hasSize(3);
    }
}