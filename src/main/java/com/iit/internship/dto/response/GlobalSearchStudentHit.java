package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One student result; identity fields come from the linked user account. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSearchStudentHit {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String studentNumber;
}
