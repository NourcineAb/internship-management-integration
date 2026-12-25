package com.iit.internship.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of a supervision assignment.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SupervisionAssignmentResponse {

    private Long id;
    private Long studentId;
    private Long teacherId;
    private Integer academicYear;
    private Instant assignedAt;
}
