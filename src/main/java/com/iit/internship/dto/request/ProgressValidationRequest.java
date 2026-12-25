package com.iit.internship.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Optional comment recorded by the academic supervisor when validating an
 * attempt. Decision fields and the acting user id are server-controlled.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressValidationRequest {

    private String validatorComment;
}
