package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.AcademicTitle;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class TeacherRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Test
    void findByDepartmentReturnsTeachers() {
        // given
        User user1 = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher1 = teacherRepository.save(PersistenceFixtures.teacher(user1, "Computer Science"));
        teacher1.setTitle(AcademicTitle.PROFESSOR);

        User user2 = userRepository.save(PersistenceFixtures.user("teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher2 = teacherRepository.save(PersistenceFixtures.teacher(user2, "Computer Science"));
        teacher2.setTitle(AcademicTitle.ASSOCIATE_PROFESSOR);

        User user3 = userRepository.save(PersistenceFixtures.user("teacher3", Role.SUPERVISOR_TEACHER));
        Teacher teacher3 = teacherRepository.save(PersistenceFixtures.teacher(user3, "Mathematics"));
        teacher3.setTitle(AcademicTitle.PROFESSOR);

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        teacher1.getSpecialties().add(specialty);
        teacher2.getSpecialties().add(specialty);
        teacher3.getSpecialties().add(specialty);
        teacherRepository.saveAll(List.of(teacher1, teacher2, teacher3));

        // when
        List<Teacher> found = teacherRepository.findByDepartment("Computer Science");

        // then
        assertThat(found).hasSize(2);
        assertThat(found).extracting(Teacher::getDepartment).containsOnly("Computer Science");
    }

    @Test
    void findBySpecialtiesIdReturnsTeachers() {
        // given
        User user1 = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher1 = teacherRepository.save(PersistenceFixtures.teacher(user1, "CS"));

        User user2 = userRepository.save(PersistenceFixtures.user("teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher2 = teacherRepository.save(PersistenceFixtures.teacher(user2, "Math"));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        teacher1.getSpecialties().add(specialty);
        teacher2.getSpecialties().add(specialty);
        teacherRepository.saveAll(List.of(teacher1, teacher2));

        // when
        List<Teacher> found = teacherRepository.findBySpecialtiesId(specialty.getId());

        // then
        assertThat(found).hasSize(2);
        assertThat(found).extracting(Teacher::getSpecialties)
                .flatExtracting(specialties -> specialties.stream().map(Specialty::getId).toList())
                .containsOnly(specialty.getId());
    }
}