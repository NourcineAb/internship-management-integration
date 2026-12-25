package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.UserRepository;

/** StudentSpecialtyAssignment has no dedicated repository, so it is persisted through the EntityManager. */
@Transactional
class StudentSpecialtyAssignmentPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void assignmentIsPersistedWithAllFields() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("sspa-student", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-SSPA-001"));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));

        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, LocalDate.of(2026, 9, 1));
        assignment.setEndDate(LocalDate.of(2026, 12, 15));

        // when
        entityManager.persist(assignment);
        entityManager.flush();

        // then
        StudentSpecialtyAssignment found = entityManager.find(StudentSpecialtyAssignment.class, assignment.getId());
        assertThat(found).isNotNull();
        assertThat(found.getStudent().getId()).isEqualTo(student.getId());
        assertThat(found.getSpecialty().getId()).isEqualTo(specialty.getId());
        assertThat(found.getAcademicYear()).isEqualTo(2026);
        assertThat(found.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(found.getEndDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void studentExposesItsSpecialtyAssignments() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("sspa-student2", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-SSPA-002"));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("GENIE"));

        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);

        // when
        flushAndClear();
        Student refreshed = studentRepository.findById(student.getId()).orElseThrow();

        // then
        assertThat(refreshed.getSpecialtyAssignments()).hasSize(1);
        assertThat(refreshed.getSpecialtyAssignments().get(0).getSpecialty().getCode()).isEqualTo(specialty.getCode());
    }
}
