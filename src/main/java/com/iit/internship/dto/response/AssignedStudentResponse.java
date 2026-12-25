package com.iit.internship.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Teacher-facing read view of an assigned student.
 *
 * <p>Only assignment and profile data are exposed: no email, account state,
 * password hash or any other credential field is included.
 */
@Getter
@AllArgsConstructor
public class AssignedStudentResponse {

    private Long id;
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String program;
    private Integer yearOfStudy;
    private Integer academicYear;
    private Instant assignedAt;
}
