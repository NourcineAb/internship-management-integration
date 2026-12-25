package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Client input for rejecting an attempt. The service keeps its own business
 * check on the rejection reason in addition to this syntactic constraint.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressRejectionRequest {

    @NotBlank
    private String rejectionReason;

    private String validatorComment;
}
