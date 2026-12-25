package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class StudentRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByStudentNumberReturnsStudent() {
        // given
        User user = PersistenceFixtures.user("student1", Role.STUDENT);
        userRepository.save(user);
        Student student = studentRepository.save(PersistenceFixtures.student(user, "STU-001"));

        // when
        Optional<Student> found = studentRepository.findByStudentNumber(student.getStudentNumber());

        // then
        assertThat(found).isPresent();
        assertThat(found.get()).isSameAs(student);
    }

    @Test
    void findByStudentNumberReturnsEmptyWhenNotFound() {
        // when
        Optional<Student> found = studentRepository.findByStudentNumber("NON-EXISTENT");

        // then
        assertThat(found).isEmpty();
    }

    @Test
    void existsByStudentNumberAndIdNotReturnsTrueWhenConflict() {
        // given
        User user1 = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student1 = studentRepository.save(PersistenceFixtures.student(user1, "STU-001"));

        User user2 = userRepository.save(PersistenceFixtures.user("student2", Role.STUDENT));
        Student student2 = studentRepository.save(PersistenceFixtures.student(user2, "STU-002"));

        // when
        boolean exists = studentRepository.existsByStudentNumberAndIdNot(student1.getStudentNumber(), student2.getId());

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void existsByStudentNumberAndIdNotReturnsFalseWhenSameId() {
        // given
        User user = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(user, "STU-001"));

        // when
        boolean exists = studentRepository.existsByStudentNumberAndIdNot(student.getStudentNumber(), student.getId());

        // then
        assertThat(exists).isFalse();
    }

    @Test
    void existsByStudentNumberAndIdNotReturnsFalseWhenNoConflict() {
        // given
        User user = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(user, "STU-001"));

        // when
        boolean exists = studentRepository.existsByStudentNumberAndIdNot(
                student.getStudentNumber() + "-other", student.getId());

        // then
        assertThat(exists).isFalse();
    }
}
