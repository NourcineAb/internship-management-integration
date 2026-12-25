package com.iit.internship.validator;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;

/**
 * Access-control rules for the Progress Management module.
 *
 * <p>Kept separate from {@link ProgressRuleValidator}, which owns the already
 * validated business rules. Every method derives the acting identity from the
 * authenticated {@link ApplicationUserPrincipal}; no caller-supplied user id or
 * role is accepted.
 *
 * <p>Identity relations used here:
 * <ul>
 *   <li>Student.id == User.id, so compare with {@code internship.student.id};</li>
 *   <li>Teacher.id == User.id, so compare with
 *       {@code internship.supervision.teacher.id};</li>
 *   <li>IndustrialSupervisor owns its own id, so compare
 *       {@code principal.userId} with {@code internship.industrialSupervisor.user.id}.
 *       It is never compared with {@code IndustrialSupervisor.id}.</li>
 * </ul>
 */
@Component
public class ProgressAccessPolicy {

    public void assertStudentOwner(ApplicationUserPrincipal principal, Internship internship) {
        requireExactRole(principal, Role.STUDENT, "Only a student can access student progress operations");
        if (internship == null || internship.getStudent() == null
                || !sameUser(principal, internship.getStudent().getId())) {
            throw new AccessDeniedException("A student may only access progress of their own internship");
        }
    }

    public void assertTeacherAssignee(ApplicationUserPrincipal principal, Internship internship) {
        requireExactRole(
                principal,
                Role.SUPERVISOR_TEACHER,
                "Only an academic supervisor can access supervisor progress operations");
        if (internship == null
                || internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null
                || !sameUser(principal, internship.getSupervision().getTeacher().getId())) {
            throw new AccessDeniedException(
                    "An academic supervisor may only access progress of an assigned internship");
        }
    }

    public void assertIndustrialAssignee(ApplicationUserPrincipal principal, Internship internship) {
        requireExactRole(
                principal,
                Role.INDUSTRIAL_SUPERVISOR,
                "Only an industrial supervisor can access industrial progress views");
        if (internship == null || internship.getIndustrialSupervisor() == null) {
            throw new AccessDeniedException("No industrial supervisor is assigned to this internship");
        }
        User linkedUser = internship.getIndustrialSupervisor().getUser();
        if (linkedUser == null || !sameUser(principal, linkedUser.getId())) {
            throw new AccessDeniedException(
                    "An industrial supervisor may only access progress of an assigned internship");
        }
    }

    private void requireExactRole(ApplicationUserPrincipal principal, Role expected, String message) {
        if (principal == null || principal.getRole() != expected) {
            // This also refuses PEDAGOGICAL_ADMIN on every Progress Management operation.
            throw new AccessDeniedException(message);
        }
    }

    private boolean sameUser(ApplicationUserPrincipal principal, Long otherUserId) {
        Long principalUserId = principal.getUserId();
        return principalUserId != null && principalUserId.equals(otherUserId);
    }
}
