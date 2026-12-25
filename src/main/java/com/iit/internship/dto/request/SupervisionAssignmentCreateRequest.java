package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Input to assign a teacher to a student for an academic year.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupervisionAssignmentCreateRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long teacherId;

    @NotNull
    private Integer academicYear;
}
