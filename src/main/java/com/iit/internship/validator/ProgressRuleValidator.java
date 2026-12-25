package com.iit.internship.validator;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;

/**
 * Pure business rules for progress attempts. No repository or service
 * dependencies: all required entities are supplied by ProgressManagementService.
 */
@Component
public class ProgressRuleValidator {

    /**
     * Only VALIDATED and IN_PROGRESS internships are tracked. The two
     * COMPANY combinations without academic supervision are excluded.
     */
    public boolean isEligible(Internship internship) {
        return internship != null
                && isEligible(internship.getStatus(), internship.getType(), internship.getLocation());
    }

    /**
     * Same rule for read-only views that expose scalar fields instead of the
     * JPA entity (the SSR controllers work with {@code InternshipResponse}).
     */
    public boolean isEligible(
            InternshipStatus status, InternshipType type, InternshipLocation location) {
        return hasTrackedStatus(status) && !isExcludedCompanyCombination(type, location);
    }

    public void assertInternshipEligible(Internship internship) {
        if (internship == null) {
            throw new IllegalArgumentException("Internship is required");
        }
        if (isEligible(internship)) {
            return;
        }
        if (!hasTrackedStatus(internship.getStatus())) {
            throw new IllegalStateException(
                    "Progress is only available for a VALIDATED or IN_PROGRESS internship");
        }
        throw new IllegalStateException(
                "This internship type and location is excluded from academic progress tracking");
    }

    private boolean hasTrackedStatus(InternshipStatus status) {
        return status == InternshipStatus.VALIDATED || status == InternshipStatus.IN_PROGRESS;
    }

    private boolean isExcludedCompanyCombination(InternshipType type, InternshipLocation location) {
        return location == InternshipLocation.COMPANY
                && (type == InternshipType.INITIAL || type == InternshipType.PERFECTIONNEMENT);
    }

    public void assertStudent(User actor, Internship internship) {
        if (actor == null) {
            throw new IllegalArgumentException("Actor user is required");
        }
        if (actor.getRole() != Role.STUDENT) {
            throw new SecurityException("Only a student can submit progress");
        }
        if (internship == null || internship.getStudent() == null) {
            throw new IllegalArgumentException("Internship student is required");
        }
        if (!Objects.equals(actor.getId(), internship.getStudent().getId())) {
            throw new SecurityException("A student can only submit progress for their own internship");
        }
    }

    public void assertPercentage(Integer percentage) {
        if (percentage != null && (percentage < 0 || percentage > 100)) {
            throw new IllegalArgumentException("Progress percentage must be between 0 and 100");
        }
    }

    /**
     * Every attempt needs at least one well-formed deliverable belonging to
     * the internship concerned. URLs are the only storage mechanism.
     */
    public void assertDeliverables(List<Deliverable> deliverables, Internship internship) {
        if (deliverables == null || deliverables.isEmpty()) {
            throw new IllegalArgumentException("At least one deliverable is required");
        }
        if (internship == null || internship.getId() == null) {
            throw new IllegalArgumentException("A persisted internship is required for deliverables");
        }
        for (Deliverable deliverable : deliverables) {
            if (deliverable == null) {
                throw new IllegalArgumentException("Deliverable must not be null");
            }
            if (deliverable.getId() != null) {
                throw new IllegalStateException("Only new deliverables can be attached to a progress attempt");
            }
            if (deliverable.getProgressSubmission() != null) {
                throw new IllegalStateException("Deliverable is already associated with an attempt");
            }
            if (deliverable.getType() == null) {
                throw new IllegalArgumentException("Deliverable type is required");
            }
            if (deliverable.getTitle() == null || deliverable.getTitle().isBlank()) {
                throw new IllegalArgumentException("Deliverable title is required");
            }
            if (deliverable.getUrl() == null || deliverable.getUrl().isBlank()) {
                throw new IllegalArgumentException("Deliverable URL is required");
            }
            if (deliverable.getInternship() == null
                    || !Objects.equals(deliverable.getInternship().getId(), internship.getId())) {
                throw new IllegalStateException("Deliverable must belong to the internship concerned");
            }
        }
    }

    /**
     * INITIAL has no prerequisite; MIDTERM needs a latest VALIDATED INITIAL
     * attempt and FINAL needs a latest VALIDATED MIDTERM attempt.
     */
    public void assertStageOrder(ProgressStage stage, List<ProgressSubmission> submissions) {
        if (stage == null) {
            throw new IllegalArgumentException("Progress stage is required");
        }
        if (stage == ProgressStage.MIDTERM) {
            ProgressSubmission initial = latest(submissions, ProgressStage.INITIAL);
            if (initial == null || initial.getStatus() != ProgressStatus.VALIDATED) {
                throw new IllegalStateException("MIDTERM requires a VALIDATED INITIAL attempt");
            }
        } else if (stage == ProgressStage.FINAL) {
            ProgressSubmission midterm = latest(submissions, ProgressStage.MIDTERM);
            if (midterm == null || midterm.getStatus() != ProgressStatus.VALIDATED) {
                throw new IllegalStateException("FINAL requires a VALIDATED MIDTERM attempt");
            }
        }
    }

    /**
     * A first attempt is always allowed; any later attempt must follow a
     * rejection. SUBMITTED and VALIDATED attempts cannot be resubmitted.
     */
    public void assertNewAttemptAllowed(ProgressSubmission latestAttempt) {
        if (latestAttempt != null && latestAttempt.getStatus() != ProgressStatus.REJECTED) {
            throw new IllegalStateException("Only a rejected attempt can be resubmitted");
        }
    }

    /**
     * Cumulative conditions: SUPERVISOR_TEACHER role and identity with
     * internship.supervision.teacher. No duplicate supervisor field is used.
     */
    public void assertDecisionAuthority(User actor, Internship internship) {
        if (actor == null) {
            throw new IllegalArgumentException("Actor user is required");
        }
        if (actor.getRole() != Role.SUPERVISOR_TEACHER) {
            throw new SecurityException("Only the academic supervisor can decide on progress");
        }
        if (internship == null || internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null) {
            throw new IllegalStateException("No academic supervisor is assigned to this internship");
        }
        if (!Objects.equals(actor.getId(), internship.getSupervision().getTeacher().getId())) {
            throw new SecurityException("Only the assigned academic supervisor can decide on progress");
        }
    }

    public void assertDecisionAllowed(ProgressSubmission submission) {
        if (submission == null) {
            throw new IllegalArgumentException("Progress submission is required");
        }
        if (submission.getStatus() != ProgressStatus.SUBMITTED) {
            throw new IllegalStateException("Only a SUBMITTED attempt can receive a decision");
        }
    }

    public void assertRejectionReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A non-blank rejection reason is required");
        }
    }

    private ProgressSubmission latest(List<ProgressSubmission> submissions, ProgressStage stage) {
        if (submissions == null) {
            return null;
        }
        ProgressSubmission latest = null;
        for (ProgressSubmission submission : submissions) {
            if (submission == null || submission.getStage() != stage || submission.getAttemptNumber() == null) {
                continue;
            }
            if (latest == null || submission.getAttemptNumber() > latest.getAttemptNumber()) {
                latest = submission;
            }
        }
        return latest;
    }
}
