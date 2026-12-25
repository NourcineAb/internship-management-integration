package com.iit.internship.dto.response;

import java.time.Instant;

import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Append-only status audit view. Actors and internships are represented by ids
 * only; no entity is exposed.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipStatusHistoryResponse {

    private Long id;

    private Long internshipId;

    private InternshipStatus fromStatus;

    private InternshipStatus toStatus;

    private InternshipStatusChangeType eventType;

    private String reason;

    private Long actorId;

    private Instant occurredAt;
}
