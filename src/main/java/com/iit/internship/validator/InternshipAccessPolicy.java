package com.iit.internship.validator;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;

/**
 * Access-control rules for the Internship REST API.
 *
 * <p>Kept separate from {@link InternshipRuleValidator}, which owns the already
 * implemented business rules. This class only decides who may reach an
 * operation; every identity and role comes from the authenticated
 * {@link ApplicationUserPrincipal}, never from a client payload.
 *
 * <p>Identity relations, aligned with {@link ProgressAccessPolicy}:
 * <ul>
 *   <li>Student.id == User.id, so ownership compares with
 *       {@code internship.student.id};</li>
 *   <li>Teacher.id == User.id, so academic assignment compares with
 *       {@code internship.supervision.teacher.id};</li>
 *   <li>IndustrialSupervisor has its own id, so assignment compares
 *       {@code principal.userId} with {@code internship.industrialSupervisor.user.id},
 *       never with {@code IndustrialSupervisor.id}.</li>
 * </ul>
 */
@Component
public class InternshipAccessPolicy {

    /** Only a student may create an internship for their own account. */
    public void assertStudentCreator(ApplicationUserPrincipal principal) {
        requireRole(principal, Role.STUDENT, "Only a student can create an internship request");
    }

    /**
     * Read scope: admins see everything, students their own internships,
     * academic supervisors their assigned internships and industrial supervisors
     * the internships assigned to their user account.
     */
    public void assertCanRead(ApplicationUserPrincipal principal, Internship internship) {
        Role role = requireKnownRole(principal);
        switch (role) {
            case PEDAGOGICAL_ADMIN -> {
                return;
            }
            case STUDENT -> assertOwnedByStudent(principal, internship);
            case SUPERVISOR_TEACHER -> assertAssignedTeacher(principal, internship);
            case INDUSTRIAL_SUPERVISOR -> assertAssignedIndustrial(principal, internship);
        }
    }

    /**
     * Supervisor observations are readable only by the teacher assigned to the
     * internship and by the owning student. Industrial supervisors and admins
     * get no additional permission on this dedicated route.
     */
    public void assertCanReadSupervisorObservations(
            ApplicationUserPrincipal principal, Internship internship) {
        Role role = requireKnownRole(principal);
        if (role == Role.SUPERVISOR_TEACHER) {
            assertAssignedTeacher(principal, internship);
            return;
        }
        if (role == Role.STUDENT) {
            assertOwnedByStudent(principal, internship);
            return;
        }
        throw new AccessDeniedException("Not authorized to read supervisor observations");
    }

    /** Submitting remains a student-only operation on the student's own internship. */
    public void assertStudentOwner(ApplicationUserPrincipal principal, Internship internship) {
        requireRole(principal, Role.STUDENT, "Only a student can submit their own internship");
        assertOwnedByStudent(principal, internship);
    }

    /**
     * The existing DRAFT detail edit may be reached by the owning student or a
     * pedagogical admin. Supervisors are explicitly refused.
     */
    public void assertCanEditDetails(ApplicationUserPrincipal principal, Internship internship) {
        Role role = requireKnownRole(principal);
        if (role == Role.PEDAGOGICAL_ADMIN) {
            return;
        }
        if (role == Role.STUDENT) {
            assertOwnedByStudent(principal, internship);
            return;
        }
        throw new AccessDeniedException(
                "Only the owning student or a pedagogical admin can edit internship details");
    }

    /**
     * Industrial feedback is write-restricted to the exact supervisor assigned
     * to that internship. The role must be INDUSTRIAL_SUPERVISOR: an admin may
     * read industrial data but must never act as the company supervisor.
     */
    public void assertIndustrialAssignee(ApplicationUserPrincipal principal, Internship internship) {
        requireRole(
                principal,
                Role.INDUSTRIAL_SUPERVISOR,
                "Only the assigned industrial supervisor can add industrial feedback");
        assertAssignedIndustrial(principal, internship);
    }

    /** Status decisions are administrative operations. */
    public void assertAdminDecision(ApplicationUserPrincipal principal) {
        requireRole(
                principal,
                Role.PEDAGOGICAL_ADMIN,
                "Only a pedagogical admin can perform internship status decisions");
    }

    /** Guards the role switch used to scope list queries. */
    public Role requireKnownRole(ApplicationUserPrincipal principal) {
        if (principal == null || principal.getRole() == null || principal.getUserId() == null) {
            throw new AccessDeniedException("A fully identified authenticated user is required");
        }
        return principal.getRole();
    }

    private void assertOwnedByStudent(ApplicationUserPrincipal principal, Internship internship) {
        if (internship == null || internship.getStudent() == null
                || !sameUser(principal, internship.getStudent().getId())) {
            throw new AccessDeniedException("A student may only access their own internship");
        }
    }

    private void assertAssignedTeacher(ApplicationUserPrincipal principal, Internship internship) {
        if (internship == null
                || internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null
                || !sameUser(principal, internship.getSupervision().getTeacher().getId())) {
            throw new AccessDeniedException(
                    "An academic supervisor may only access an assigned internship");
        }
    }

    private void assertAssignedIndustrial(ApplicationUserPrincipal principal, Internship internship) {
        if (internship == null || internship.getIndustrialSupervisor() == null) {
            throw new AccessDeniedException("No industrial supervisor is assigned to this internship");
        }
        User linkedUser = internship.getIndustrialSupervisor().getUser();
        if (linkedUser == null || !sameUser(principal, linkedUser.getId())) {
            throw new AccessDeniedException(
                    "An industrial supervisor may only access an assigned internship");
        }
    }

    private void requireRole(ApplicationUserPrincipal principal, Role expected, String message) {
        requireKnownRole(principal);
        if (principal.getRole() != expected) {
            throw new AccessDeniedException(message);
        }
    }

    private boolean sameUser(ApplicationUserPrincipal principal, Long otherUserId) {
        Long principalUserId = principal.getUserId();
        return principalUserId != null && principalUserId.equals(otherUserId);
    }
}
