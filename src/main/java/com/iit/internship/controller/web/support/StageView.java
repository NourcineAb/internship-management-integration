package com.iit.internship.controller.web.support;

import java.util.List;

import com.iit.internship.dto.response.ProgressSubmissionResponse;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;

/**
 * Read-only presentation of one progress stage: every attempt in order plus
 * the latest one. The status is that of the latest attempt, or PENDING when no
 * attempt exists. No transition rule is evaluated here; the services decide.
 */
public record StageView(
        ProgressStage stage,
        ProgressStatus status,
        List<ProgressSubmissionResponse> attempts,
        ProgressSubmissionResponse latest) {

    public static List<StageView> build(List<ProgressSubmissionResponse> submissions) {
        return java.util.Arrays.stream(ProgressStage.values())
                .map(stage -> {
                    List<ProgressSubmissionResponse> attempts = submissions.stream()
                            .filter(s -> s.getStage() == stage)
                            .sorted(java.util.Comparator.comparing(
                                    ProgressSubmissionResponse::getAttemptNumber,
                                    java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder())))
                            .toList();
                    ProgressSubmissionResponse latest = attempts.isEmpty() ? null : attempts.get(attempts.size() - 1);
                    ProgressStatus status = latest == null ? ProgressStatus.PENDING : latest.getStatus();
                    return new StageView(stage, status, attempts, latest);
                })
                .toList();
    }

    public int index() {
        return stage.ordinal() + 1;
    }

    /** Percentage reported by the latest attempt, or null. */
    public Integer percentage() {
        return latest == null ? null : latest.getProgressPercentage();
    }
}
