package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.SupervisionAssignmentResponse;
import com.iit.internship.entity.SupervisionAssignment;

/**
 * Stateless mapping from SupervisionAssignment to DTO.
 */
@Component
public class SupervisionAssignmentMapper {

    public SupervisionAssignmentResponse toResponse(SupervisionAssignment assignment) {
        if (assignment == null) {
            return null;
        }
        return new SupervisionAssignmentResponse(
                assignment.getId(),
                assignment.getStudent() == null ? null : assignment.getStudent().getId(),
                assignment.getTeacher() == null ? null : assignment.getTeacher().getId(),
                assignment.getAcademicYear(),
                assignment.getAssignedAt());
    }

    public List<SupervisionAssignmentResponse> toResponses(List<SupervisionAssignment> assignments) {
        if (assignments == null || assignments.isEmpty()) {
            return List.of();
        }
        List<SupervisionAssignmentResponse> responses = new ArrayList<>(assignments.size());
        for (SupervisionAssignment assignment : assignments) {
            responses.add(toResponse(assignment));
        }
        return responses;
    }
}
