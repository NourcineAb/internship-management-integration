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
 * Restricted attempt view for the assigned industrial supervisor. Academic
 * decision data (decider, decision date, validator comment and rejection
 * reason) is deliberately absent.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressSubmissionIndustrialResponse {

    private Long id;

    private Long internshipId;

    private ProgressStage stage;

    private Integer attemptNumber;

    private ProgressStatus status;

    private String summary;

    private Integer progressPercentage;

    private LocalDate reportedAt;

    private Instant submittedAt;

    private List<DeliverableResponse> deliverables;
}
