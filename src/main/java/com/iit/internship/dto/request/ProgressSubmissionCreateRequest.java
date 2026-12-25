package com.iit.internship.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import com.iit.internship.entity.ProgressStage;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Client input for one progress attempt. The internship id comes from the
 * request path and the acting user id from the authenticated principal, so
 * neither is accepted here.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressSubmissionCreateRequest {

    @NotNull
    private ProgressStage stage;

    private String summary;

    @Min(0)
    @Max(100)
    private Integer progressPercentage;

    private LocalDate reportedAt;

    @NotEmpty
    @Valid
    private List<DeliverableCreateRequest> deliverables;
}
