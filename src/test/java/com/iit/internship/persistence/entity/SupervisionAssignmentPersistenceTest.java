package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class SupervisionAssignmentPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void assignmentIsPersistedWithAllFields() {
        // given
        SupervisionAssignment assignment = saveAssignment("sua-student", "STU-SUA-001", "sua-teacher", 2026);

        // when
        SupervisionAssignment found = supervisionAssignmentRepository.findById(assignment.getId()).orElseThrow();

        // then
        assertThat(found.getStudent().getId()).isEqualTo(assignment.getStudent().getId());
        assertThat(found.getTeacher().getId()).isEqualTo(assignment.getTeacher().getId());
        assertThat(found.getAcademicYear()).isEqualTo(2026);
        assertThat(found.getAssignedAt()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void studentAndTeacherExposeTheirAssignments() {
        // given
        SupervisionAssignment assignment = saveAssignment("sua-student2", "STU-SUA-002", "sua-teacher2", 2026);

        // when
        flushAndClear();
        Student student = studentRepository.findById(assignment.getStudent().getId()).orElseThrow();
        Teacher teacher = teacherRepository.findById(assignment.getTeacher().getId()).orElseThrow();

        // then - the owning-side rows are linked to the student and teacher by id
        assertThat(student.getSupervisionAssignments()).hasSize(1);
        assertThat(student.getSupervisionAssignments().get(0).getId()).isEqualTo(assignment.getId());
        assertThat(teacher.getSupervisionAssignments()).hasSize(1);
        assertThat(teacher.getSupervisionAssignments().get(0).getId()).isEqualTo(assignment.getId());
    }

    @Test
    void uniqueConstraintOnStudentTeacherAndYear() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("sua-student3", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-SUA-003"));
        User teacherUser = userRepository.save(PersistenceFixtures.user("sua-teacher3", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        SupervisionAssignment first = new SupervisionAssignment(
                student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"));
        supervisionAssignmentRepository.save(first);
        SupervisionAssignment duplicate = new SupervisionAssignment(
                student, teacher, 2026, Instant.parse("2026-01-02T00:00:00Z"));

        // when/then - (student_id, teacher_id, academic_year) is a database unique constraint
        assertThrows(DataIntegrityViolationException.class, () -> {
            supervisionAssignmentRepository.save(duplicate);
            supervisionAssignmentRepository.flush();
        });
    }

    private SupervisionAssignment saveAssignment(
            String studentKey, String studentNumber, String teacherKey, int year) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(teacherKey, Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));

        SupervisionAssignment assignment = new SupervisionAssignment(
                student, teacher, year, Instant.parse("2026-01-01T00:00:00Z"));
        return supervisionAssignmentRepository.save(assignment);
    }
}
