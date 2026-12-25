package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Selectable academic supervision assignment for the current student. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SupervisionAssignmentOptionResponse {

    private Long id;
    private Long teacherId;
    private String teacherFirstName;
    private String teacherLastName;
    private Integer academicYear;
}
