package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Mandatory reason for the existing REJECT and CANCEL transitions. No status
 * or decision value is accepted from the client.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipReasonRequest {

    @NotBlank
    @Size(max = 2000)
    private String reason;
}
