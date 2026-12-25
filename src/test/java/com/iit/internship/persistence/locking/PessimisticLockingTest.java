package com.iit.internship.persistence.locking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.UserRepository;

@TestPropertySource(properties = {
        "spring.datasource.hikari.connection-timeout=5000"
})
class PessimisticLockingTest extends AbstractPersistenceIntegrationTest {

    private final String fixtureSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    private final List<Runnable> cleanupActions = new ArrayList<>();

    private String fixtureKey(String key) {
        return key + "-" + fixtureSuffix;
    }

    private <T> T track(T entity, Consumer<T> cleanup) {
        cleanupActions.add(() -> cleanup.accept(entity));
        return entity;
    }

    @AfterEach
    void cleanUpCreatedFixtures() {
        for (int index = cleanupActions.size() - 1; index >= 0; index--) {
            cleanupActions.get(index).run();
        }
    }

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * Persists and commits the given assignment outside the test's (deliberately
     * absent) transaction so the raw JDBC lock checks run on committed rows.
     */
    private void commitAssignment(StudentSpecialtyAssignment assignment) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            entityManager.persist(assignment);
            entityManager.flush();
        });
    }

    private void deleteAssignment(StudentSpecialtyAssignment assignment) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            StudentSpecialtyAssignment managed = entityManager.find(StudentSpecialtyAssignment.class, assignment.getId());
            if (managed != null) {
                entityManager.remove(managed);
            }
        });
    }

    @Test
    @DirtiesContext
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void studentRepositoryFindByIdForUpdateLocksRow() throws Exception {
        // given
        User studentUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student1"), Role.STUDENT)), userRepository::delete);
        Student student = track(studentRepository.save(PersistenceFixtures.student(studentUser, fixtureKey("STU-001"))), studentRepository::delete);

        User teacherUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("teacher1"), Role.SUPERVISOR_TEACHER)), userRepository::delete);
        Teacher teacher = track(teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS")), teacherRepository::delete);
        SupervisionAssignment supervision = track(supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"))), supervisionAssignmentRepository::delete);

        // when: main thread holds the lock
        try (Connection c1 = dataSource.getConnection()) {
            c1.setAutoCommit(false);
            try (Statement stmt1 = c1.createStatement()) {
                stmt1.executeQuery("SELECT * FROM students WHERE user_id = " + student.getId() + " FOR UPDATE");

                // second connection tries to lock the same row
                AtomicReference<Exception> exceptionRef = new AtomicReference<>();
                CountDownLatch latch = new CountDownLatch(2);
                ExecutorService exec = Executors.newSingleThreadExecutor();

                exec.submit(() -> {
                    try (Connection c2 = dataSource.getConnection()) {
                        c2.setAutoCommit(false);
                        c2.createStatement().execute("SET lock_timeout = '2000'");
                        try (Statement stmt2 = c2.createStatement()) {
                            stmt2.executeQuery("SELECT * FROM students WHERE user_id = " + student.getId() + " FOR UPDATE");
                        }
                    } catch (SQLException e) {
                        exceptionRef.set(e);
                    } finally {
                        latch.countDown();
                    }
                });

                // wait for second thread to timeout
                latch.await(5, TimeUnit.SECONDS);
                exec.shutdownNow();

                c1.commit();

                // then
                assertThat(exceptionRef.get()).isInstanceOf(SQLException.class);
                assertThat(exceptionRef.get().getMessage()).contains("canceling statement due to lock timeout");
            }
        }
    }

    @Test
    @DirtiesContext
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void progressSubmissionRepositoryFindByIdForUpdateLocksRow() throws Exception {
        // given
        User studentUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student2"), Role.STUDENT)), userRepository::delete);
        Student student = track(studentRepository.save(PersistenceFixtures.student(studentUser, fixtureKey("STU-002"))), studentRepository::delete);

        User companyUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("company2"), Role.INDUSTRIAL_SUPERVISOR)), userRepository::delete);
        Company company = track(companyRepository.save(PersistenceFixtures.company(fixtureKey("REG-002"))), companyRepository::delete);

        User teacherUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("teacher2"), Role.SUPERVISOR_TEACHER)), userRepository::delete);
        Teacher teacher = track(teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "Math")), teacherRepository::delete);
        SupervisionAssignment supervision = track(supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"))), supervisionAssignmentRepository::delete);

        Specialty specialty = track(specialtyRepository.save(PersistenceFixtures.specialty(fixtureKey("MATH"))), specialtyRepository::delete);
        StudentSpecialtyAssignment assignment = track(
                PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1)), this::deleteAssignment);
        commitAssignment(assignment);

        Internship internship = track(internshipRepository.save(PersistenceFixtures.internship(
                "Stage", student, company, assignment, InternshipType.PFA, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS)), internshipRepository::delete);

        User submittedBy = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student2-sub"), Role.STUDENT)), userRepository::delete);
        ProgressSubmission submission = track(progressSubmissionRepository.save(PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED, submittedBy)), progressSubmissionRepository::delete);

        // when
        try (Connection c1 = dataSource.getConnection()) {
            c1.setAutoCommit(false);
            try (Statement stmt1 = c1.createStatement()) {
                stmt1.executeQuery("SELECT * FROM progress_submissions WHERE id = " + submission.getId() + " FOR UPDATE");

                AtomicReference<Exception> exceptionRef = new AtomicReference<>();
                CountDownLatch latch = new CountDownLatch(2);
                ExecutorService exec = Executors.newSingleThreadExecutor();

                exec.submit(() -> {
                    try (Connection c2 = dataSource.getConnection()) {
                        c2.setAutoCommit(false);
                        c2.createStatement().execute("SET lock_timeout = '2000'");
                        try (Statement stmt2 = c2.createStatement()) {
                            stmt2.executeQuery("SELECT * FROM progress_submissions WHERE id = " + submission.getId() + " FOR UPDATE");
                        }
                    } catch (SQLException e) {
                        exceptionRef.set(e);
                    } finally {
                        latch.countDown();
                    }
                });

                latch.await(5, TimeUnit.SECONDS);
                exec.shutdownNow();

                c1.commit();

                // then
                assertThat(exceptionRef.get()).isInstanceOf(SQLException.class);
                assertThat(exceptionRef.get().getMessage()).contains("canceling statement due to lock timeout");
            }
        }
    }

    @Test
    @DirtiesContext
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void internshipRepositoryFindByIdForUpdateLocksRow() throws Exception {
        // given
        User studentUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student3"), Role.STUDENT)), userRepository::delete);
        Student student = track(studentRepository.save(PersistenceFixtures.student(studentUser, fixtureKey("STU-003"))), studentRepository::delete);

        User companyUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("company3"), Role.INDUSTRIAL_SUPERVISOR)), userRepository::delete);
        Company company = track(companyRepository.save(PersistenceFixtures.company(fixtureKey("REG-003"))), companyRepository::delete);

        User teacherUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("teacher3"), Role.SUPERVISOR_TEACHER)), userRepository::delete);
        Teacher teacher = track(teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "Physics")), teacherRepository::delete);
        SupervisionAssignment supervision = track(supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"))), supervisionAssignmentRepository::delete);

        Specialty specialty = track(specialtyRepository.save(PersistenceFixtures.specialty(fixtureKey("PHYS"))), specialtyRepository::delete);
        StudentSpecialtyAssignment assignment = track(
                PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1)), this::deleteAssignment);
        commitAssignment(assignment);

        Internship internship = track(internshipRepository.save(PersistenceFixtures.internship(
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED)), internshipRepository::delete);

        // when
        try (Connection c1 = dataSource.getConnection()) {
            c1.setAutoCommit(false);
            try (Statement stmt1 = c1.createStatement()) {
                stmt1.executeQuery("SELECT * FROM internships WHERE id = " + internship.getId() + " FOR UPDATE");

                AtomicReference<Exception> exceptionRef = new AtomicReference<>();
                CountDownLatch latch = new CountDownLatch(2);
                ExecutorService exec = Executors.newSingleThreadExecutor();

                exec.submit(() -> {
                    try (Connection c2 = dataSource.getConnection()) {
                        c2.setAutoCommit(false);
                        c2.createStatement().execute("SET lock_timeout = '2000'");
                        try (Statement stmt2 = c2.createStatement()) {
                            stmt2.executeQuery("SELECT * FROM internships WHERE id = " + internship.getId() + " FOR UPDATE");
                        }
                    } catch (SQLException e) {
                        exceptionRef.set(e);
                    } finally {
                        latch.countDown();
                    }
                });

                latch.await(5, TimeUnit.SECONDS);
                exec.shutdownNow();

                c1.commit();

                // then
                assertThat(exceptionRef.get()).isInstanceOf(SQLException.class);
                assertThat(exceptionRef.get().getMessage()).contains("canceling statement due to lock timeout");
            }
        }
    }

    @Test
    @Transactional
    void repositoryFindByIdForUpdateReturnsEntity() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user(fixtureKey("student4"), Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, fixtureKey("STU-004")));

        // when
        var optional = studentRepository.findByIdForUpdate(student.getId());

        // then
        assertThat(optional).isPresent();
        assertThat(optional.get()).isSameAs(student);
    }
}
