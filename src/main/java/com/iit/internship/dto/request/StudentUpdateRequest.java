package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pedagogical admin input for the editable student profile fields.
 * Account identity and credentials are deliberately not part of this payload.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentUpdateRequest {

    @NotBlank
    @Size(max = 50)
    private String studentNumber;

    @Size(max = 150)
    private String program;

    private Integer yearOfStudy;

    @Size(max = 30)
    private String phone;
}
