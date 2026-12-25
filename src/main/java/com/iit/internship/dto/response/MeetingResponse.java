package com.iit.internship.dto.response;

import java.time.Instant;
import java.time.LocalDateTime;

import com.iit.internship.entity.MeetingMode;
import com.iit.internship.entity.MeetingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of a meeting. Relations reduced to scalar ids/names.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponse {

    private Long id;

    private Long internshipId;

    private Long organizerId;
    private String organizerFirstName;
    private String organizerLastName;
    private String organizerEmail;

    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private MeetingMode mode;
    private String locationOrLink;
    private String agenda;
    private MeetingStatus status;

    private Instant createdAt;
    private Instant updatedAt;
}
