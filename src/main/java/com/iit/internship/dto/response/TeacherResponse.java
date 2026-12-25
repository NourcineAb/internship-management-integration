package com.iit.internship.dto.response;

import com.iit.internship.entity.AcademicTitle;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of a teacher profile with user identity.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;

    private AcademicTitle title;
    private String department;
    private String office;
    private String phone;
}
