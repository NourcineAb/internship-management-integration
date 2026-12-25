package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class SupervisionAssignmentRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByStudentIdAndAcademicYearReturnsAssignments() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        SupervisionAssignment assignment1 = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));
        SupervisionAssignment assignment2 = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2027, Instant.parse("2027-01-01T00:00:00Z")));

        // when
        List<SupervisionAssignment> found = supervisionAssignmentRepository.findByStudentIdAndAcademicYear(
                student.getId(), 2026);

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0)).isSameAs(assignment1);
    }

    @Test
    void findByTeacherIdReturnsAssignments() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        SupervisionAssignment assignment1 = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));
        SupervisionAssignment assignment2 = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2027, Instant.parse("2027-01-01T00:00:00Z")));

        // when
        List<SupervisionAssignment> found = supervisionAssignmentRepository.findByTeacherId(teacher.getId());

        // then
        assertThat(found).hasSize(2);
    }

    @Test
    void existsByStudentIdAndTeacherIdAndAcademicYearReturnsTrueWhenExists() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        // when
        boolean exists = supervisionAssignmentRepository.existsByStudentIdAndTeacherIdAndAcademicYear(
                student.getId(), teacher.getId(), 2026);

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void existsByStudentIdAndTeacherIdAndAcademicYearReturnsFalseWhenNotExists() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        // when
        boolean exists = supervisionAssignmentRepository.existsByStudentIdAndTeacherIdAndAcademicYear(
                student.getId(), teacher.getId(), 2026);

        // then
        assertThat(exists).isFalse();
    }
}