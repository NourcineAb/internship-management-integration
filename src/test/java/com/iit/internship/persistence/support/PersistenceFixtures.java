package com.iit.internship.persistence.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.iit.internship.entity.Address;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.ContactPerson;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.DeliverableType;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.MeetingMode;
import com.iit.internship.entity.MeetingStatus;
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

/** Readable builders for persistence tests; no ids are assigned manually. */
public final class PersistenceFixtures {

    private static String unique(String key) {
        return key + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private PersistenceFixtures() {
    }

    public static User user(String key, Role role) {
        String uniqueKey = unique(key);
        return new User(uniqueKey + "@persistence.test", "hash-" + uniqueKey, "First", "Last", role);
    }

    public static Student student(User user, String studentNumber) {
        return new Student(user, unique(studentNumber));
    }

    public static Teacher teacher(User user, String department) {
        Teacher teacher = new Teacher(user);
        teacher.setDepartment(department);
        return teacher;
    }

    public static Company company(String registrationNumber) {
        String uniqueRegistrationNumber = unique(registrationNumber);
        Company company = new Company("Company " + uniqueRegistrationNumber, uniqueRegistrationNumber, "Tunisia");
        company.setAddress(new Address("1 persistence street", "Building A", "1000", "Tunis"));
        company.setContact(new ContactPerson("Contact", "Person", "contact@persistence.test", "+21600000000"));
        return company;
    }

    public static Specialty specialty(String code) {
        String uniqueCode = unique(code);
        return new Specialty(uniqueCode, "Name " + uniqueCode);
    }

    public static StudentSpecialtyAssignment assignment(
            Student student, Specialty specialty, LocalDate startDate) {
        return new StudentSpecialtyAssignment(student, specialty, 2026, startDate);
    }

    public static SupervisionAssignment supervision(Student student, Teacher teacher, int academicYear) {
        return new SupervisionAssignment(
                student, teacher, academicYear, Instant.parse("2026-01-01T00:00:00Z"));
    }

    public static IndustrialSupervisor industrial(String name, Company company, User user) {
        IndustrialSupervisor supervisor = new IndustrialSupervisor(name, company);
        supervisor.setUser(user);
        supervisor.setEmail(name.replace(' ', '.').toLowerCase() + "@persistence.test");
        return supervisor;
    }

    public static Internship internship(
            String title,
            Student student,
            Company company,
            StudentSpecialtyAssignment assignment,
            InternshipType type,
            InternshipLocation location,
            InternshipStatus status) {
        Internship internship = new Internship(
                title,
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 6, 30),
                student,
                company,
                type,
                location);
        internship.setStudentSpecialtyAssignment(assignment);
        internship.setStatus(status);
        return internship;
    }

    public static ProgressSubmission submission(
            Internship internship,
            ProgressStage stage,
            int attemptNumber,
            ProgressStatus status,
            User submittedBy) {
        return new ProgressSubmission(
                internship,
                stage,
                attemptNumber,
                status,
                "Summary " + attemptNumber,
                50,
                LocalDate.of(2026, 3, 1),
                Instant.parse("2026-03-01T10:00:00Z"),
                submittedBy);
    }

    public static Deliverable deliverable(
            Internship internship,
            ProgressSubmission submission,
            DeliverableType type,
            String title) {
        Deliverable deliverable = new Deliverable(
                internship, type, title, "https://persistence.test/" + title.replace(' ', '-'));
        deliverable.setProgressSubmission(submission);
        return deliverable;
    }

    public static Meeting meeting(Internship internship, Teacher organizer, int durationMinutes) {
        return new Meeting(
                internship,
                organizer,
                LocalDateTime.of(2026, 3, 10, 10, 0),
                durationMinutes,
                MeetingMode.VIDEO,
                MeetingStatus.PLANNED);
    }
}
