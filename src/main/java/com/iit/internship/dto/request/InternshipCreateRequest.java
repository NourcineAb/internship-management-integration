package com.iit.internship.dto.request;

import java.time.LocalDate;

import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Student input for a new internship request. The acting student and the actor
 * are taken exclusively from the authenticated principal, so no student id,
 * user id, role, status or history field is accepted here. The type/location
 * supervision matrix remains enforced by {@code InternshipService}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipCreateRequest {

    @NotBlank
    @Size(max = 200)
    private String title;

    private String description;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    @NotNull
    private InternshipType type;

    @NotNull
    private InternshipLocation location;

    private Long companyId;

    /** Academic supervision assignment, required by the matrix when applicable. */
    private Long supervisionId;

    /** Industrial supervisor, required by the matrix when applicable. */
    private Long industrialSupervisorId;
}
