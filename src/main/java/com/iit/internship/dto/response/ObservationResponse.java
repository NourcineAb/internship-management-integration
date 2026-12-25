package com.iit.internship.dto.response;

import java.time.Instant;

import com.iit.internship.entity.ObservationType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of an observation. Relations are reduced to scalar ids and no JPA
 * entity or collection is serialized.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ObservationResponse {

    private Long id;

    private Long internshipId;

    private Long meetingId;

    private Long authorId;

    private String authorFirstName;

    private String authorLastName;

    private ObservationType type;

    private String content;

    private Instant createdAt;
}
