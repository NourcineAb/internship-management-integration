package com.iit.internship.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Input for the existing DRAFT detail edit operation. Only the scalar fields
 * accepted by {@code InternshipService.updateDetails} are present: no status,
 * owner, company or supervisor relation can be changed through this payload.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipUpdateRequest {

    @NotBlank
    @Size(max = 200)
    private String title;

    private String description;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;
}
