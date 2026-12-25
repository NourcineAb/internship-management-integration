package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Address;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.ContactPerson;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class CompanyPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IndustrialSupervisorRepository industrialSupervisorRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Test
    void companyIsPersistedWithAddressAndContactAndSupervisors() {
        // given
        Company company = PersistenceFixtures.company("REG-001");
        companyRepository.save(company);

        // when
        Company found = companyRepository.findByRegistrationNumber(company.getRegistrationNumber()).orElseThrow();

        // then
        assertThat(found.getId()).isNotNull();
        assertThat(found.getName()).isEqualTo(company.getName());
        assertThat(found.getRegistrationNumber()).isEqualTo(company.getRegistrationNumber());
        assertThat(found.getCountry()).isEqualTo("Tunisia");
        assertThat(found.getAddress()).isNotNull();
        assertThat(found.getAddress().getLine1()).isEqualTo("1 persistence street");
        assertThat(found.getContact()).isNotNull();
        assertThat(found.getContact().getEmail()).isEqualTo("contact@persistence.test");
    }

    @Test
    void companyHasBidirectionalRelationshipWithInternshipsAndSupervisors() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Company company = companyRepository.save(PersistenceFixtures.company("REG-001"));

        User industrialUser = userRepository.save(PersistenceFixtures.user("industrial1", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = industrialSupervisorRepository.save(
                PersistenceFixtures.industrial("Supervisor", company, industrialUser));

        Internship internship = PersistenceFixtures.internship(
                "Stage", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED);
        internship.setIndustrialSupervisor(supervisor);
        internship.setSupervision(supervision);
        internship = internshipRepository.save(internship);
        entityManager.flush();
        // The parent's collections were registered as "loaded" when the company
        // was persisted, so they never lazy-load from the database. Clearing the
        // session forces findById to re-read the company row and its collections.
        entityManager.clear();

        // when
        Company refreshed = companyRepository.findById(company.getId()).orElseThrow();

        // then
        assertThat(refreshed.getInternships()).hasSize(1);
        assertThat(refreshed.getInternships().get(0).getTitle()).isEqualTo("Stage");
        assertThat(refreshed.getIndustrialSupervisors()).hasSize(1);
        assertThat(refreshed.getIndustrialSupervisors().get(0).getName()).isEqualTo("Supervisor");
    }

    @Test
    void registrationNumberIsUniqueConstraint() {
        // given
        Company company1 = companyRepository.save(PersistenceFixtures.company("REG-001"));

        // when/then
        Company company2 = new Company("Company 2", company1.getRegistrationNumber(), "Tunisia");
        company2.setAddress(new Address("Line 1", "Line 2", "1000", "Tunis"));
        company2.setContact(new ContactPerson("Contact", "Person", "contact2@test.com", "+21600000001"));

        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () -> {
            companyRepository.save(company2);
            companyRepository.flush();
        });
    }
}
