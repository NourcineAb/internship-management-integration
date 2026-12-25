package com.iit.internship.dto.response;

import java.time.Instant;

import com.iit.internship.entity.DeliverableType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read-only view of a deliverable, including the attempt it belongs to.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DeliverableResponse {

    private Long id;

    private DeliverableType type;

    private String title;

    private String url;

    private Long progressSubmissionId;

    private Instant submittedAt;
}
