package com.iit.internship.persistence.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.User;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.UserRepository;

/**
 * Spring-managed {@code @Transactional} service used by
 * {@link TransactionRollbackTest} to prove rollback behavior.
 *
 * <p>It is declared as a top-level test class (not nested inside the test)
 * because a nested {@code @Configuration} class would replace the primary
 * configuration of the {@code @SpringBootTest} context and hide every JPA
 * repository. As a top-level {@code @Service} it is picked up by the main
 * application's component scan, so it becomes a proxied bean in the very
 * same application context that provides the repositories.
 */
@Service
public class RollbackService {

    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;

    public RollbackService(
            StudentRepository studentRepository,
            InternshipRepository internshipRepository,
            UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void updateInternshipAndCreateStudent(
            Long internshipId,
            Long studentId,
            String newTitle,
            String duplicateUserEmail,
            String duplicateStudentNumber) {
        var internship = internshipRepository.findById(internshipId).orElseThrow();
        internship.setTitle(newTitle);

        // duplicate student number -> unique constraint violation on flush -> rollback
        var duplicateUser = new User(duplicateUserEmail, "hash-dup", "Dup", "Person", Role.STUDENT);
        userRepository.save(duplicateUser);
        var duplicateStudent = new Student(duplicateUser, duplicateStudentNumber);
        studentRepository.save(duplicateStudent);
        studentRepository.flush();

        throw new RuntimeException("Simulated failure - rollback expected");
    }
}
