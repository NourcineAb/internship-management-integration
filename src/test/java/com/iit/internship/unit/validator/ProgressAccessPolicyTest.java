package com.iit.internship.unit.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.validator.ProgressAccessPolicy;

/**
 * Unit tests for the Progress Management access policy.
 *
 * <p>The policy is instantiated directly; principals are built from real
 * {@link User} values with no Spring context and no database.
 */
class ProgressAccessPolicyTest {

    private final ProgressAccessPolicy policy = new ProgressAccessPolicy();

    private static User user(long id, Role role) {
        User user = new User("user" + id + "@test.local", "hash", "First", "Last", role);
        user.setId(id);
        return user;
    }

    private static ApplicationUserPrincipal principal(long id, Role role) {
        return new ApplicationUserPrincipal(user(id, role));
    }

    private static ApplicationUserPrincipal principalWithoutId(Role role) {
        return new ApplicationUserPrincipal(
                new User("no-id@test.local", "hash", "First", "Last", role));
    }

    private static Student student(long id) {
        Student student = new Student(user(id, Role.STUDENT), "STU-" + id);
        student.setId(id);
        return student;
    }

    private static Teacher teacher(long id) {
        Teacher teacher = new Teacher(user(id, Role.SUPERVISOR_TEACHER));
        teacher.setId(id);
        return teacher;
    }

    private static Internship internshipWithStudent(long internshipId, long studentId) {
        Internship internship = new Internship(
                "Internship " + internshipId,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                student(studentId),
                null,
                InternshipType.PFA,
                InternshipLocation.COMPANY);
        internship.setId(internshipId);
        return internship;
    }

    private static Internship internshipWithTeacher(long internshipId, long teacherId) {
        Internship internship = internshipWithStudent(internshipId, 100L);
        internship.setSupervision(new SupervisionAssignment(
                internship.getStudent(), teacher(teacherId), 2026, Instant.now()));
        return internship;
    }

    private static Internship internshipWithIndustrial(long internshipId, long industrialUserId) {
        Internship internship = internshipWithStudent(internshipId, 100L);
        IndustrialSupervisor supervisor = new IndustrialSupervisor("Company supervisor", null);
        supervisor.setId(industrialUserId + 1000L);
        supervisor.setUser(user(industrialUserId, Role.INDUSTRIAL_SUPERVISOR));
        internship.setIndustrialSupervisor(supervisor);
        return internship;
    }

    @Test
    void assertStudentOwner_acceptsOwningStudent() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatCode(() -> policy.assertStudentOwner(principal(10L, Role.STUDENT), internship))
                .doesNotThrowAnyException();
    }

    @Test
    void assertStudentOwner_rejectsOtherStudent() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatThrownBy(() -> policy.assertStudentOwner(principal(20L, Role.STUDENT), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("their own internship");
    }

    @Test
    void assertStudentOwner_rejectsTeacherRole() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatThrownBy(() -> policy.assertStudentOwner(principal(30L, Role.SUPERVISOR_TEACHER), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only a student");
    }

    @Test
    void assertStudentOwner_rejectsAdminRole() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatThrownBy(() -> policy.assertStudentOwner(principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only a student");
    }

    @Test
    void assertStudentOwner_rejectsNullPrincipal() {
        assertThatThrownBy(() -> policy.assertStudentOwner(null, internshipWithStudent(1L, 10L)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void assertStudentOwner_rejectsPrincipalWithoutUserId() {
        assertThatThrownBy(() -> policy.assertStudentOwner(
                principalWithoutId(Role.STUDENT), internshipWithStudent(1L, 10L)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("their own internship");
    }

    @Test
    void assertStudentOwner_rejectsInternshipWithoutStudent() {
        Internship internship = internshipWithStudent(1L, 10L);
        internship.setStudent(null);
        assertThatThrownBy(() -> policy.assertStudentOwner(principal(10L, Role.STUDENT), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("their own internship");
    }

    @Test
    void assertTeacherAssignee_acceptsAssignedTeacher() {
        Internship internship = internshipWithTeacher(1L, 30L);
        assertThatCode(() -> policy.assertTeacherAssignee(
                principal(30L, Role.SUPERVISOR_TEACHER), internship))
                .doesNotThrowAnyException();
    }

    @Test
    void assertTeacherAssignee_rejectsUnassignedTeacher() {
        Internship internship = internshipWithTeacher(1L, 30L);
        assertThatThrownBy(() -> policy.assertTeacherAssignee(
                principal(40L, Role.SUPERVISOR_TEACHER), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertTeacherAssignee_rejectsStudentRole() {
        Internship internship = internshipWithTeacher(1L, 30L);
        assertThatThrownBy(() -> policy.assertTeacherAssignee(principal(10L, Role.STUDENT), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only an academic supervisor");
    }

    @Test
    void assertTeacherAssignee_rejectsAdminRole() {
        Internship internship = internshipWithTeacher(1L, 30L);
        assertThatThrownBy(() -> policy.assertTeacherAssignee(
                principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only an academic supervisor");
    }

    @Test
    void assertTeacherAssignee_rejectsInternshipWithoutSupervision() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatThrownBy(() -> policy.assertTeacherAssignee(
                principal(30L, Role.SUPERVISOR_TEACHER), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertTeacherAssignee_rejectsSupervisionWithoutTeacher() {
        Internship internship = internshipWithStudent(1L, 10L);
        internship.setSupervision(new SupervisionAssignment(
                internship.getStudent(), null, 2026, Instant.now()));
        assertThatThrownBy(() -> policy.assertTeacherAssignee(
                principal(30L, Role.SUPERVISOR_TEACHER), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertIndustrialAssignee_acceptsAssignedIndustrialUser() {
        Internship internship = internshipWithIndustrial(1L, 50L);
        assertThatCode(() -> policy.assertIndustrialAssignee(
                principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                .doesNotThrowAnyException();
    }

    @Test
    void assertIndustrialAssignee_rejectsOtherIndustrialUser() {
        Internship internship = internshipWithIndustrial(1L, 50L);
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                principal(51L, Role.INDUSTRIAL_SUPERVISOR), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertIndustrialAssignee_rejectsSupervisorIdUsedAsUserId() {
        Internship internship = internshipWithIndustrial(1L, 50L);
        long supervisorEntityId = internship.getIndustrialSupervisor().getId();
        assertThat(supervisorEntityId).isNotEqualTo(50L);
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                principal(supervisorEntityId, Role.INDUSTRIAL_SUPERVISOR), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertIndustrialAssignee_rejectsInternshipWithoutIndustrialSupervisor() {
        Internship internship = internshipWithStudent(1L, 10L);
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("No industrial supervisor is assigned");
    }

    @Test
    void assertIndustrialAssignee_rejectsSupervisorWithoutLinkedUser() {
        Internship internship = internshipWithStudent(1L, 10L);
        internship.setIndustrialSupervisor(new IndustrialSupervisor("Company supervisor", null));
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internship");
    }

    @Test
    void assertIndustrialAssignee_rejectsStudentRole() {
        Internship internship = internshipWithIndustrial(1L, 50L);
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(principal(10L, Role.STUDENT), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only an industrial supervisor");
    }

    @Test
    void assertIndustrialAssignee_rejectsAdminRole() {
        Internship internship = internshipWithIndustrial(1L, 50L);
        assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only an industrial supervisor");
    }
}
