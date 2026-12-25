package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of a student profile with user identity.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;

    private String studentNumber;
    private String program;
    private Integer yearOfStudy;
    private String phone;
}
