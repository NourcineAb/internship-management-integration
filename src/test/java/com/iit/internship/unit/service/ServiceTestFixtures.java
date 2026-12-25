package com.iit.internship.unit.service;

import java.time.Instant;
import java.time.LocalDate;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;

/**
 * Shared in-memory fixtures for the five service unit test classes. All ids are
 * assigned explicitly because no persistence context is involved.
 */
final class ServiceTestFixtures {

    private ServiceTestFixtures() {
    }

    static User user(long id, Role role) {
        User user = new User("user" + id + "@test.local", "hash", "First", "Last", role);
        user.setId(id);
        return user;
    }

    static ApplicationUserPrincipal principal(long id, Role role) {
        return new ApplicationUserPrincipal(user(id, role));
    }

    static Student student(long id) {
        Student student = new Student(user(id, Role.STUDENT), "STU-" + id);
        student.setId(id);
        return student;
    }

    static Teacher teacher(long id) {
        Teacher teacher = new Teacher(user(id, Role.SUPERVISOR_TEACHER));
        teacher.setId(id);
        return teacher;
    }

    static Company company(long id) {
        Company company = new Company("Company " + id, "REG-" + id, "Tunisia");
        company.setId(id);
        return company;
    }

    static Specialty specialty(long id, String code) {
        Specialty specialty = new Specialty(code, "Specialty " + code);
        specialty.setId(id);
        specialty.setActive(true);
        return specialty;
    }

    static StudentSpecialtyAssignment assignment(
            long id, Student student, Specialty specialty, LocalDate startDate) {
        StudentSpecialtyAssignment assignment =
                new StudentSpecialtyAssignment(student, specialty, 2026, startDate);
        assignment.setId(id);
        return assignment;
    }

    static SupervisionAssignment supervision(long id, Student student, Teacher teacher) {
        SupervisionAssignment supervision =
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z"));
        supervision.setId(id);
        return supervision;
    }

    static IndustrialSupervisor industrial(long id, User user, Company company) {
        IndustrialSupervisor supervisor = new IndustrialSupervisor("Industrial " + id, company);
        supervisor.setId(id);
        supervisor.setUser(user);
        return supervisor;
    }

    static Internship internship(
            long id, Student student, InternshipStatus status,
            InternshipType type, InternshipLocation location) {
        Internship internship = new Internship(
                "Internship " + id,
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 6, 30),
                student,
                null,
                type,
                location);
        internship.setId(id);
        internship.setStatus(status);
        return internship;
    }

    static ProgressSubmission submission(
            long id, Internship internship, ProgressStage stage,
            int attemptNumber, ProgressStatus status, User submittedBy) {
        ProgressSubmission submission = new ProgressSubmission(
                internship,
                stage,
                attemptNumber,
                status,
                "Summary " + attemptNumber,
                50,
                LocalDate.of(2026, 3, 1),
                Instant.parse("2026-03-01T10:00:00Z"),
                submittedBy);
        submission.setId(id);
        return submission;
    }
}
