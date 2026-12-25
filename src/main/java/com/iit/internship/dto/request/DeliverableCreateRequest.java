package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.iit.internship.entity.DeliverableType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Client input for a brand-new deliverable. No identifier is accepted so an
 * existing deliverable can never be reassigned to another attempt.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeliverableCreateRequest {

    @NotNull
    private DeliverableType type;

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 2048)
    private String url;
}
