package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.InternshipResponse;
import com.iit.internship.dto.response.InternshipStatusHistoryResponse;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStatusHistory;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;

/**
 * Stateless entity-to-DTO mapping for internships and their status history.
 *
 * <p>Only scalar fields are copied. Because every mapping call is made from a
 * transactional service method, the LAZY relations read here are initialized
 * inside that transaction and no proxy or collection is ever serialized.
 */
@Component
public class InternshipMapper {

    public InternshipResponse toResponse(Internship internship) {
        if (internship == null) {
            return null;
        }

        StudentSpecialtyAssignment assignment = internship.getStudentSpecialtyAssignment();
        Specialty specialty = assignment == null ? null : assignment.getSpecialty();
        Company company = internship.getCompany();
        SupervisionAssignment supervision = internship.getSupervision();
        Teacher teacher = supervision == null ? null : supervision.getTeacher();
        IndustrialSupervisor industrialSupervisor = internship.getIndustrialSupervisor();
        User industrialUser = industrialSupervisor == null ? null : industrialSupervisor.getUser();

        return new InternshipResponse(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus(),
                internship.getType(),
                internship.getLocation(),
                internship.getStudent() == null ? null : internship.getStudent().getId(),
                specialty == null ? null : specialty.getId(),
                specialty == null ? null : specialty.getCode(),
                specialty == null ? null : specialty.getName(),
                assignment == null ? null : assignment.getAcademicYear(),
                company == null ? null : company.getId(),
                company == null ? null : company.getName(),
                company == null ? null : company.getRegistrationNumber(),
                supervision == null ? null : supervision.getId(),
                teacher == null ? null : teacher.getId(),
                teacher == null || teacher.getUser() == null ? null : teacher.getUser().getFirstName(),
                teacher == null || teacher.getUser() == null ? null : teacher.getUser().getLastName(),
                teacher == null || teacher.getUser() == null ? null : teacher.getUser().getEmail(),
                industrialSupervisor == null ? null : industrialSupervisor.getId(),
                industrialSupervisor == null ? null : industrialSupervisor.getName(),
                industrialUser == null ? null : industrialUser.getEmail(),
                internship.getCreatedAt(),
                internship.getUpdatedAt());
    }

    public List<InternshipResponse> toResponses(List<Internship> internships) {
        if (internships == null || internships.isEmpty()) {
            return List.of();
        }
        List<InternshipResponse> responses = new ArrayList<>(internships.size());
        for (Internship internship : internships) {
            responses.add(toResponse(internship));
        }
        return responses;
    }

    public InternshipStatusHistoryResponse toHistoryResponse(InternshipStatusHistory history) {
        if (history == null) {
            return null;
        }
        return new InternshipStatusHistoryResponse(
                history.getId(),
                history.getInternship() == null ? null : history.getInternship().getId(),
                history.getFromStatus(),
                history.getToStatus(),
                history.getEventType(),
                history.getReason(),
                history.getActor() == null ? null : history.getActor().getId(),
                history.getOccurredAt());
    }
}
