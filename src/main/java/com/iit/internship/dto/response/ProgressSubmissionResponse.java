package com.iit.internship.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Full attempt view for the owning student and the assigned academic
 * supervisor, including decision metadata and deliverables.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressSubmissionResponse {

    private Long id;

    private Long internshipId;

    private ProgressStage stage;

    private Integer attemptNumber;

    private ProgressStatus status;

    private String summary;

    private Integer progressPercentage;

    private LocalDate reportedAt;

    private Instant submittedAt;

    private Long submittedById;

    private Long decidedById;

    private Instant decidedAt;

    private String validatorComment;

    private String rejectionReason;

    private List<DeliverableResponse> deliverables;
}
