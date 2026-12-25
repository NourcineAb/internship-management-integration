package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import com.iit.internship.entity.IndustrialSupervisor;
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
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class InternshipRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IndustrialSupervisorRepository industrialSupervisorRepository;

    @Test
    void findByStudentIdReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "Internship 1", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "Internship 2", student, company, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findByStudentId(student.getId());

        // then
        assertThat(found).hasSize(2);
        assertThat(found).extracting(Internship::getTitle).containsExactlyInAnyOrder("Internship 1", "Internship 2");
    }

    @Test
    void findByStatusReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "Validated", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "Draft", student, company, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findByStatus(InternshipStatus.VALIDATED);

        // then
        assertThat(found).contains(internship1).doesNotContain(internship2);
    }

    @Test
    void findByTypeReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "PFE", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "INITIAL", student, company, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findByType(InternshipType.PFE);

        // then
        assertThat(found).contains(internship1).doesNotContain(internship2);
    }

    @Test
    void findByLocationReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "Company", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "University", student, company, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findByLocation(InternshipLocation.COMPANY);

        // then
        assertThat(found).contains(internship1).doesNotContain(internship2);
    }

    @Test
    void findBySupervisionIdReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = PersistenceFixtures.internship(
                "With Supervision", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED);
        internship1.setSupervision(supervision);
        internship1 = internshipRepository.save(internship1);

        Internship internship2 = new Internship(
                "Without Supervision", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, company, InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
        internship2.setStatus(InternshipStatus.DRAFT);
        internship2 = internshipRepository.save(internship2);

        internshipRepository.saveAll(List.of(internship1, internship2));

        // when
        List<Internship> found = internshipRepository.findBySupervisionId(supervision.getId());

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getSupervision()).isSameAs(supervision);
    }

    @Test
    void findByIndustrialSupervisorIdReturnsInternships() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        User industrialUser = userRepository.save(PersistenceFixtures.user("industrial1", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = industrialSupervisorRepository.save(
                PersistenceFixtures.industrial("Supervisor", company, industrialUser));

        Internship internship1 = PersistenceFixtures.internship(
                "With Industrial Supervisor", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED);
        internship1.setIndustrialSupervisor(supervisor);
        internship1 = internshipRepository.save(internship1);

        Internship internship2 = new Internship(
                "Without Industrial Supervisor", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, null, InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
        internship2.setStatus(InternshipStatus.DRAFT);
        internship2 = internshipRepository.save(internship2);

        internshipRepository.saveAll(List.of(internship1, internship2));

        // when
        List<Internship> found = internshipRepository.findByIndustrialSupervisorId(supervisor.getId());

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getIndustrialSupervisor()).isSameAs(supervisor);
    }

    @Test
    void findByStudentSpecialtyAssignmentIdReturnsInternships() {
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
        StudentSpecialtyAssignment assignment1 = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment1);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "With Assignment", student, company, assignment1, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Specialty specialty2 = specialtyRepository.save(PersistenceFixtures.specialty("MATH"));
        StudentSpecialtyAssignment assignment2 = PersistenceFixtures.assignment(student, specialty2, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment2);
        entityManager.flush();

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "With Other Assignment", student, company, assignment2, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        internshipRepository.saveAll(List.of(internship1, internship2));

        // when
        List<Internship> found = internshipRepository.findByStudentSpecialtyAssignmentId(assignment1.getId());

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getStudentSpecialtyAssignment()).isSameAs(assignment1);
    }

    @Test
    void findByCompanyIdReturnsInternships() {
        // given
        User studentUser = userRepository.save(PersistenceFixtures.user("student1", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-001"));

        User companyUser = userRepository.save(PersistenceFixtures.user("company1", Role.INDUSTRIAL_SUPERVISOR));
        Company company1 = companyRepository.save(PersistenceFixtures.company("REG-001"));
        Company company2 = companyRepository.save(PersistenceFixtures.company("REG-002"));

        User teacherUser = userRepository.save(PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "Company 1", student, company1, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "Company 2", student, company2, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findByCompanyId(company1.getId());

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCompany()).isSameAs(company1);
    }

    @Test
    void findAllByOrderByIdAscReturnsOrderedList() {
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
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(student, specialty, LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        Internship internship1 = internshipRepository.save(PersistenceFixtures.internship(
                "Alpha", student, company, assignment, InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.VALIDATED));

        Internship internship2 = internshipRepository.save(PersistenceFixtures.internship(
                "Beta", student, company, assignment, InternshipType.INITIAL, InternshipLocation.UNIVERSITY, InternshipStatus.DRAFT));

        // when
        List<Internship> found = internshipRepository.findAllByOrderByIdAsc();

        // then
        assertThat(found).filteredOn(internship -> internship.getStudent().getId().equals(student.getId()))
                .extracting(Internship::getTitle)
                .containsExactly("Alpha", "Beta");
    }
}
