package com.iit.internship.persistence.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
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
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

/**
 * Verifies transaction rollback behavior: when a transactional service call
 * fails mid-way, no data written by that transaction is persisted.
 *
 * <p>This class is intentionally NOT {@code @Transactional}: every setup
 * repository call commits immediately, and the {@code @Transactional} service
 * method runs in its own transaction that the test observes from the outside.
 * The service itself lives in the top-level {@link RollbackService} class of
 * this package so it is component-scanned into the shared application context.
 */
class TransactionRollbackTest extends AbstractPersistenceIntegrationTest {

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
    private RollbackService rollbackService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * Persists and commits the given assignment in its own transaction: this
     * test class is deliberately not {@code @Transactional}, so the shared
     * entity manager has no transaction to persist into.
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
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void rollbackRevertsAllChangesOnFailure() {
        // given - committed setup: a student already owns the number STU-DUPLICATE
        User dupUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student-dup"), Role.STUDENT)), userRepository::delete);
        Student dupStudent = track(studentRepository.save(
                PersistenceFixtures.student(dupUser, fixtureKey("STU-DUPLICATE"))), studentRepository::delete);
        String duplicateStudentNumber = dupStudent.getStudentNumber();

        User studentUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("student1"), Role.STUDENT)), userRepository::delete);
        Student student = track(studentRepository.save(PersistenceFixtures.student(studentUser, fixtureKey("STU-001"))), studentRepository::delete);

        User companyUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("company1"), Role.INDUSTRIAL_SUPERVISOR)), userRepository::delete);
        Company company = track(companyRepository.save(PersistenceFixtures.company(fixtureKey("REG-001"))), companyRepository::delete);

        User teacherUser = track(userRepository.save(PersistenceFixtures.user(fixtureKey("teacher1"), Role.SUPERVISOR_TEACHER)), userRepository::delete);
        Teacher teacher = track(teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS")), teacherRepository::delete);
        SupervisionAssignment supervision = track(supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"))), supervisionAssignmentRepository::delete);

        Specialty specialty = track(specialtyRepository.save(PersistenceFixtures.specialty(fixtureKey("INFO"))), specialtyRepository::delete);
        StudentSpecialtyAssignment assignment = track(new StudentSpecialtyAssignment(
                student, specialty, 2026, LocalDate.of(2026, 9, 1)), this::deleteAssignment);
        commitAssignment(assignment);

        Internship internship = track(new Internship(
                "Stage", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, company, InternshipType.PFE, InternshipLocation.COMPANY), internshipRepository::delete);
        internship.setStudentSpecialtyAssignment(assignment);
        internship.setStatus(InternshipStatus.VALIDATED);
        internshipRepository.save(internship);

        // when/then - the service fails on the flush of a duplicate student number,
        // so every change it made must be rolled back
        assertThatThrownBy(() -> rollbackService.updateInternshipAndCreateStudent(
                internship.getId(), student.getId(), "New Title",
                fixtureKey("rollback-duplicate") + "@persistence.test", duplicateStudentNumber))
                .isInstanceOf(DataIntegrityViolationException.class);

        // then - the internship title change was rolled back
        var foundInternship = internshipRepository.findById(internship.getId()).orElseThrow();
        assertThat(foundInternship.getTitle()).isEqualTo("Stage");

        // then - no duplicate row was created; the number still belongs to the
        // original committed student
        var foundDuplicate = studentRepository.findByStudentNumber(duplicateStudentNumber);
        assertThat(foundDuplicate).isPresent();
        assertThat(foundDuplicate.get().getId()).isEqualTo(dupStudent.getId());
    }
}
