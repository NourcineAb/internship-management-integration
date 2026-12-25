package com.iit.internship.persistence.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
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
 * Verifies JPA dirty checking: modifications to a managed entity inside a
 * transaction are flushed to the database without an explicit save call.
 */
@Transactional
class DirtyCheckingTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private StudentRepository studentRepository;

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

    @Test
    void dirtyCheckingPersistsModificationsWithoutExplicitSave() {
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

        Internship internship = new Internship(
                "Original Title", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, company, InternshipType.PFE, InternshipLocation.COMPANY);
        internship.setStatus(InternshipStatus.VALIDATED);
        internship = internshipRepository.save(internship);

        // flush and clear so we start from a fresh persistence context
        flushAndClear();

        // when - modify a managed entity without calling save
        var found = internshipRepository.findById(internship.getId()).orElseThrow();
        found.setTitle("Dirty-Checked Title");
        internshipRepository.flush();

        // then - modification persisted via dirty checking
        var refreshed = internshipRepository.findById(internship.getId()).orElseThrow();
        assertThat(refreshed.getTitle()).isEqualTo("Dirty-Checked Title");

        // when - modify student entity
        flushAndClear();
        var foundStudent = studentRepository.findById(student.getId()).orElseThrow();
        foundStudent.setProgram("Computer Science");
        studentRepository.flush();

        // then
        var refreshedStudent = studentRepository.findById(student.getId()).orElseThrow();
        assertThat(refreshedStudent.getProgram()).isEqualTo("Computer Science");
    }
}