package com.iit.internship.unit.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Nested;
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
import com.iit.internship.validator.InternshipAccessPolicy;

/**
 * Unit tests for the Internship REST API access policy.
 *
 * <p>The policy is instantiated directly; all principals come from in-memory
 * {@link User} values. No Spring context, no Mockito and no database are used.
 */
class InternshipAccessPolicyTest {

    private final InternshipAccessPolicy policy = new InternshipAccessPolicy();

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

    private static ApplicationUserPrincipal principalWithoutRole() {
        return new ApplicationUserPrincipal(
                new User("no-role@test.local", "hash", "First", "Last", null));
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

    @Nested
    class IdentityGuard {

        @Test
        void requireKnownRole_acceptsEveryRoleWithIdentifiedUser() {
            for (Role role : Role.values()) {
                assertThatCode(() -> policy.requireKnownRole(principal(1L, role)))
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void requireKnownRole_rejectsNullPrincipal() {
            assertThatThrownBy(() -> policy.requireKnownRole(null))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("fully identified authenticated user");
        }

        @Test
        void requireKnownRole_rejectsPrincipalWithoutRole() {
            assertThatThrownBy(() -> policy.requireKnownRole(principalWithoutRole()))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("fully identified authenticated user");
        }

        @Test
        void requireKnownRole_rejectsPrincipalWithoutUserId() {
            assertThatThrownBy(() -> policy.requireKnownRole(principalWithoutId(Role.STUDENT)))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("fully identified authenticated user");
        }
    }

    @Nested
    class CreationAndRead {

        @Test
        void assertStudentCreator_acceptsStudent() {
            assertThatCode(() -> policy.assertStudentCreator(principal(10L, Role.STUDENT)))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertStudentCreator_rejectsOtherRoles() {
            for (Role role : List.of(
                    Role.PEDAGOGICAL_ADMIN, Role.SUPERVISOR_TEACHER, Role.INDUSTRIAL_SUPERVISOR)) {
                assertThatThrownBy(() -> policy.assertStudentCreator(principal(1L, role)))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("Only a student can create");
            }
        }

        @Test
        void assertCanRead_acceptsAdminEvenWithoutInternship() {
            // Documents the current short-circuit: admin read never inspects the internship.
            assertThatCode(() -> policy.assertCanRead(
                    principal(60L, Role.PEDAGOGICAL_ADMIN), null))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanRead_acceptsOwningStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatCode(() -> policy.assertCanRead(principal(10L, Role.STUDENT), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanRead_rejectsOtherStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatThrownBy(() -> policy.assertCanRead(principal(20L, Role.STUDENT), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("their own internship");
        }

        @Test
        void assertCanRead_acceptsAssignedTeacher() {
            Internship internship = internshipWithTeacher(1L, 30L);
            assertThatCode(() -> policy.assertCanRead(
                    principal(30L, Role.SUPERVISOR_TEACHER), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanRead_rejectsUnassignedTeacher() {
            Internship internship = internshipWithTeacher(1L, 30L);
            assertThatThrownBy(() -> policy.assertCanRead(
                    principal(40L, Role.SUPERVISOR_TEACHER), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void assertCanRead_acceptsAssignedIndustrialUser() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatCode(() -> policy.assertCanRead(
                    principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanRead_rejectsUnassignedIndustrialUser() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatThrownBy(() -> policy.assertCanRead(
                    principal(51L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void assertCanRead_rejectsIndustrialEntityIdInsteadOfUserId() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            long supervisorEntityId = internship.getIndustrialSupervisor().getId();
            assertThatThrownBy(() -> policy.assertCanRead(
                    principal(supervisorEntityId, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }
    }

    @Nested
    class SupervisorObservations {

        @Test
        void assertCanReadSupervisorObservations_acceptsAssignedTeacher() {
            Internship internship = internshipWithTeacher(1L, 30L);
            assertThatCode(() -> policy.assertCanReadSupervisorObservations(
                    principal(30L, Role.SUPERVISOR_TEACHER), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanReadSupervisorObservations_rejectsUnassignedTeacher() {
            Internship internship = internshipWithTeacher(1L, 30L);
            assertThatThrownBy(() -> policy.assertCanReadSupervisorObservations(
                    principal(40L, Role.SUPERVISOR_TEACHER), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void assertCanReadSupervisorObservations_acceptsOwningStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatCode(() -> policy.assertCanReadSupervisorObservations(
                    principal(10L, Role.STUDENT), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanReadSupervisorObservations_rejectsOtherStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatThrownBy(() -> policy.assertCanReadSupervisorObservations(
                    principal(20L, Role.STUDENT), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void assertCanReadSupervisorObservations_rejectsAdmin() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatThrownBy(() -> policy.assertCanReadSupervisorObservations(
                    principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Not authorized to read supervisor observations");
        }

        @Test
        void assertCanReadSupervisorObservations_rejectsAssignedIndustrialUser() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatThrownBy(() -> policy.assertCanReadSupervisorObservations(
                    principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Not authorized to read supervisor observations");
        }
    }

    @Nested
    class StudentOperations {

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
        void assertStudentOwner_rejectsAdmin() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatThrownBy(() -> policy.assertStudentOwner(
                    principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Only a student can submit");
        }

        @Test
        void assertCanEditDetails_acceptsOwningStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatCode(() -> policy.assertCanEditDetails(principal(10L, Role.STUDENT), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanEditDetails_acceptsAdmin() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatCode(() -> policy.assertCanEditDetails(
                    principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertCanEditDetails_rejectsOtherStudent() {
            Internship internship = internshipWithStudent(1L, 10L);
            assertThatThrownBy(() -> policy.assertCanEditDetails(principal(20L, Role.STUDENT), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("their own internship");
        }

        @Test
        void assertCanEditDetails_rejectsTeacher() {
            Internship internship = internshipWithTeacher(1L, 30L);
            assertThatThrownBy(() -> policy.assertCanEditDetails(
                    principal(30L, Role.SUPERVISOR_TEACHER), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Only the owning student or a pedagogical admin");
        }

        @Test
        void assertCanEditDetails_rejectsIndustrialSupervisor() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatThrownBy(() -> policy.assertCanEditDetails(
                    principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Only the owning student or a pedagogical admin");
        }
    }

    @Nested
    class IndustrialFeedbackAndDecisions {

        @Test
        void assertIndustrialAssignee_acceptsAssignedIndustrialUser() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatCode(() -> policy.assertIndustrialAssignee(
                    principal(50L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertIndustrialAssignee_rejectsUnassignedIndustrialUser() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                    principal(51L, Role.INDUSTRIAL_SUPERVISOR), internship))
                    .isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void assertIndustrialAssignee_rejectsAdminEvenOnAssignedInternship() {
            Internship internship = internshipWithIndustrial(1L, 50L);
            assertThatThrownBy(() -> policy.assertIndustrialAssignee(
                    principal(60L, Role.PEDAGOGICAL_ADMIN), internship))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("Only the assigned industrial supervisor");
        }

        @Test
        void assertAdminDecision_acceptsAdmin() {
            assertThatCode(() -> policy.assertAdminDecision(principal(60L, Role.PEDAGOGICAL_ADMIN)))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertAdminDecision_rejectsAllNonAdminRoles() {
            for (Role role : List.of(
                    Role.STUDENT, Role.SUPERVISOR_TEACHER, Role.INDUSTRIAL_SUPERVISOR)) {
                assertThatThrownBy(() -> policy.assertAdminDecision(principal(1L, role)))
                        .isInstanceOf(AccessDeniedException.class)
                        .hasMessageContaining("Only a pedagogical admin");
            }
        }
    }
}
