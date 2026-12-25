package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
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
class StudentPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void studentIsPersistedWithUserAndSpecialtyAssignment() {
        // given
        User user = PersistenceFixtures.user("student1", Role.STUDENT);
        userRepository.save(user);

        Specialty specialty = PersistenceFixtures.specialty("INFO");
        specialtyRepository.save(specialty);

        Student student = PersistenceFixtures.student(user, "STU-001");
        studentRepository.save(student);

        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();
        student.getSpecialtyAssignments().add(assignment);

        // when
        Student found = studentRepository.findByStudentNumber(student.getStudentNumber()).orElseThrow();

        // then
        assertThat(found.getId()).isNotNull();
        assertThat(found.getStudentNumber()).isEqualTo(student.getStudentNumber());
        assertThat(found.getUser()).isSameAs(user);
        assertThat(found.getSpecialtyAssignments()).hasSize(1);
        assertThat(found.getSpecialtyAssignments().get(0).getSpecialty().getCode()).isEqualTo(specialty.getCode());
    }

    @Test
    void studentHasBidirectionalRelationshipWithInternship() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student2", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-002"));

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

        Internship internship = PersistenceFixtures.internship(
                "Stage INFO", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED);
        internship.setSupervision(supervision);
        internship = internshipRepository.save(internship);

        // when
        student.getInternships().add(internship);
        studentRepository.save(student);
        entityManager.flush();

        // then
        Student refreshed = studentRepository.findById(student.getId()).orElseThrow();
        assertThat(refreshed.getInternships()).hasSize(1);
        assertThat(refreshed.getInternships().get(0).getTitle()).isEqualTo("Stage INFO");

        Internship found = internshipRepository.findById(internship.getId()).orElseThrow();
        assertThat(found.getStudent()).isSameAs(student);
        assertThat(found.getStudentSpecialtyAssignment()).isSameAs(assignment);
        assertThat(found.getCompany()).isSameAs(company);
        assertThat(found.getSupervision()).isSameAs(supervision);
    }

    @Test
    void foreignKeyIntegrityPreventsOrphanedStudent() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student3", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-003"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Internship internship = new Internship(
                "Stage", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, null, InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
        internship.setSupervision(supervision);
        internship.setStatus(InternshipStatus.DRAFT);
        internship = internshipRepository.save(internship);
        entityManager.flush();

        // when - delete the referenced student row directly at the database level;
        // the pending Hibernate deletes must not hide the database integrity check
        // then - the strict NO ACTION foreign keys on internships.student_id /
        // supervision_assignments.student_id reject the delete, so the student
        // can never be orphaned while still referenced
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("DELETE FROM students WHERE user_id = ?", student.getId()));
    }

    @Test
    void studentHasProgressSubmissions() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student4", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-004"));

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

        User submittedBy = userRepository.save(PersistenceFixtures.user("student4-sub", Role.STUDENT));
        progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy));
        entityManager.flush();
        // The student's collections were registered as "loaded" when the student
        // was persisted, so they never lazy-load from the database. Clearing the
        // session forces findById to re-read the student row and its collections.
        entityManager.clear();

        // when
        Student refreshed = studentRepository.findById(student.getId()).orElseThrow();

        // then
        assertThat(refreshed.getInternships()).hasSize(1);
        assertThat(refreshed.getInternships().get(0).getProgressSubmissions()).hasSize(1);
        ProgressSubmission foundSubmission = refreshed.getInternships().get(0).getProgressSubmissions().get(0);
        assertThat(foundSubmission.getStage()).isEqualTo(ProgressStage.INITIAL);
        assertThat(foundSubmission.getAttemptNumber()).isEqualTo(1);
        assertThat(foundSubmission.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
        // The submittedBy reference is read back as a lazy proxy, so compare ids
        assertThat(foundSubmission.getSubmittedBy().getId()).isEqualTo(submittedBy.getId());
    }
}
