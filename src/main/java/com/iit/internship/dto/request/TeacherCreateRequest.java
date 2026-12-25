package com.iit.internship.dto.request;

import com.iit.internship.entity.AcademicTitle;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pedagogical admin input used to provision a teacher account and its profile.
 * The role and the temporary password are never accepted from the client.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherCreateRequest {

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(max = 100)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    private String lastName;

    private AcademicTitle title;

    @Size(max = 150)
    private String department;

    @Size(max = 100)
    private String office;

    @Size(max = 30)
    private String phone;
}
