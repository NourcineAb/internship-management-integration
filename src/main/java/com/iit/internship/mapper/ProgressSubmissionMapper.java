package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.DeliverableResponse;
import com.iit.internship.dto.response.ProgressSubmissionIndustrialResponse;
import com.iit.internship.dto.response.ProgressSubmissionResponse;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.ProgressSubmission;

/**
 * Stateless entity-to-DTO mapping for progress attempts. No business rule and
 * no repository access: callers supply the deliverables already loaded inside
 * their transaction so no lazy relation is touched after it closes.
 */
@Component
public class ProgressSubmissionMapper {

    public ProgressSubmissionResponse toResponse(
            ProgressSubmission submission, List<Deliverable> deliverables) {
        if (submission == null) {
            return null;
        }
        return new ProgressSubmissionResponse(
                submission.getId(),
                internshipId(submission),
                submission.getStage(),
                submission.getAttemptNumber(),
                submission.getStatus(),
                submission.getSummary(),
                submission.getProgressPercentage(),
                submission.getReportedAt(),
                submission.getSubmittedAt(),
                submittedById(submission),
                decidedById(submission),
                submission.getDecidedAt(),
                submission.getValidatorComment(),
                submission.getRejectionReason(),
                toDeliverableResponses(deliverables));
    }

    public ProgressSubmissionIndustrialResponse toIndustrialResponse(
            ProgressSubmission submission, List<Deliverable> deliverables) {
        if (submission == null) {
            return null;
        }
        return new ProgressSubmissionIndustrialResponse(
                submission.getId(),
                internshipId(submission),
                submission.getStage(),
                submission.getAttemptNumber(),
                submission.getStatus(),
                submission.getSummary(),
                submission.getProgressPercentage(),
                submission.getReportedAt(),
                submission.getSubmittedAt(),
                toDeliverableResponses(deliverables));
    }

    public DeliverableResponse toDeliverableResponse(Deliverable deliverable) {
        if (deliverable == null) {
            return null;
        }
        return new DeliverableResponse(
                deliverable.getId(),
                deliverable.getType(),
                deliverable.getTitle(),
                deliverable.getUrl(),
                progressSubmissionId(deliverable),
                deliverable.getSubmittedAt());
    }

    public List<DeliverableResponse> toDeliverableResponses(List<Deliverable> deliverables) {
        if (deliverables == null || deliverables.isEmpty()) {
            return List.of();
        }
        List<DeliverableResponse> responses = new ArrayList<>(deliverables.size());
        for (Deliverable deliverable : deliverables) {
            responses.add(toDeliverableResponse(deliverable));
        }
        return responses;
    }

    private Long internshipId(ProgressSubmission submission) {
        return submission.getInternship() == null ? null : submission.getInternship().getId();
    }

    private Long submittedById(ProgressSubmission submission) {
        return submission.getSubmittedBy() == null ? null : submission.getSubmittedBy().getId();
    }

    private Long decidedById(ProgressSubmission submission) {
        return submission.getDecidedBy() == null ? null : submission.getDecidedBy().getId();
    }

    private Long progressSubmissionId(Deliverable deliverable) {
        ProgressSubmission submission = deliverable.getProgressSubmission();
        return submission == null ? null : submission.getId();
    }
}
