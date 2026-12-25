package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One-time creation result: the profile view plus the generated password in
 * clear text. This DTO is used only by the student creation endpoint; no other
 * read path can expose the temporary password.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class StudentCreationResponse {

    private StudentResponse profile;
    private String temporaryPassword;
}
