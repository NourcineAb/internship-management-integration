package com.iit.internship.dto.request;

import com.iit.internship.entity.AcademicTitle;

import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pedagogical admin input for the editable teacher profile fields.
 * Account identity and credentials are deliberately not part of this payload.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherUpdateRequest {

    private AcademicTitle title;

    @Size(max = 150)
    private String department;

    @Size(max = 100)
    private String office;

    @Size(max = 30)
    private String phone;
}
