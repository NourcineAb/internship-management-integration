package com.iit.internship.validator;

import java.time.LocalDate;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;

/**
 * Pure business rules for internships. No repository or service dependencies:
 * all associated entities are supplied by {@code InternshipService}.
 */
@Component
public class InternshipRuleValidator {

    public void validateRequiredFields(
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Student student,
            InternshipType type,
            InternshipLocation location) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Internship title is required");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("Internship start date is required");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("Internship end date is required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Internship end date must not be before start date");
        }
        if (student == null) {
            throw new IllegalArgumentException("Student is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Internship type is required");
        }
        if (location == null) {
            throw new IllegalArgumentException("Internship location is required");
        }
    }

    /**
     * Enforces all eight approved type/location/supervision combinations.
     */
    public void validateMatrix(
            InternshipType type,
            InternshipLocation location,
            SupervisionAssignment supervision,
            IndustrialSupervisor industrialSupervisor) {
        boolean industrialRequired;
        boolean academicRequired;

        if (location == InternshipLocation.COMPANY) {
            industrialRequired = true;
            academicRequired = type == InternshipType.PFA || type == InternshipType.PFE;
        } else {
            industrialRequired = false;
            academicRequired = true;
        }

        if (industrialRequired && industrialSupervisor == null) {
            throw new IllegalStateException(
                    "An industrial supervisor is required for this type and location");
        }
        if (!industrialRequired && industrialSupervisor != null) {
            throw new IllegalStateException(
                    "An industrial supervisor is forbidden for this type and location");
        }
        if (academicRequired && supervision == null) {
            throw new IllegalStateException(
                    "An academic supervision assignment is required for this type and location");
        }
        if (!academicRequired && supervision != null) {
            throw new IllegalStateException(
                    "An academic supervision assignment is forbidden for this type and location");
        }
    }

    public void validateCompany(
            InternshipLocation location,
            Company company,
            IndustrialSupervisor industrialSupervisor) {
        if (location == InternshipLocation.COMPANY) {
            if (company == null) {
                throw new IllegalStateException("A company is required for a COMPANY internship");
            }
            if (industrialSupervisor != null) {
                Company supervisorCompany = industrialSupervisor.getCompany();
                if (supervisorCompany == null || !sameEntity(company, supervisorCompany)) {
                    throw new IllegalStateException(
                            "The industrial supervisor must belong to the internship company");
                }
            }
        } else if (company != null) {
            throw new IllegalStateException("A company is forbidden for a UNIVERSITY internship");
        }
    }

    public void validateSupervisionStudent(Student student, SupervisionAssignment supervision) {
        if (supervision != null) {
            Student supervisedStudent = supervision.getStudent();
            if (supervisedStudent == null || !sameEntity(student, supervisedStudent)) {
                throw new IllegalStateException(
                        "The academic supervision assignment must belong to the internship student");
            }
        }
    }

    public void validateSpecialtySnapshot(
            Student student,
            LocalDate startDate,
            LocalDate endDate,
            StudentSpecialtyAssignment specialtyAssignment) {
        if (specialtyAssignment == null) {
            throw new IllegalStateException(
                    "A specialty assignment covering the internship period is required for the student");
        }
        Student assignedStudent = specialtyAssignment.getStudent();
        if (assignedStudent == null || !sameEntity(student, assignedStudent)) {
            throw new IllegalStateException(
                    "The specialty assignment must belong to the internship student");
        }
        if (specialtyAssignment.getStartDate() != null
                && specialtyAssignment.getStartDate().isAfter(startDate)) {
            throw new IllegalStateException(
                    "The specialty assignment must start on or before the internship start date");
        }
        if (specialtyAssignment.getEndDate() != null
                && specialtyAssignment.getEndDate().isBefore(endDate)) {
            throw new IllegalStateException(
                    "The specialty assignment must end on or after the internship end date");
        }
    }

    public void assertNotCancelled(Internship internship) {
        if (internship != null && internship.getStatus() == InternshipStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled internship cannot be modified");
        }
    }

    public void assertTransition(InternshipStatus from, InternshipStatus to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both current and target statuses are required");
        }
        if (from == InternshipStatus.CANCELLED || from == InternshipStatus.COMPLETED) {
            throw new IllegalStateException("No transition is allowed from " + from);
        }

        boolean allowed =
                (from == InternshipStatus.DRAFT
                        && (to == InternshipStatus.SUBMITTED || to == InternshipStatus.CANCELLED))
                || (from == InternshipStatus.SUBMITTED
                        && (to == InternshipStatus.DRAFT
                                || to == InternshipStatus.VALIDATED
                                || to == InternshipStatus.CANCELLED))
                || (from == InternshipStatus.VALIDATED
                        && (to == InternshipStatus.IN_PROGRESS || to == InternshipStatus.CANCELLED))
                || (from == InternshipStatus.IN_PROGRESS
                        && (to == InternshipStatus.COMPLETED || to == InternshipStatus.CANCELLED));

        if (!allowed) {
            throw new IllegalStateException(
                    "Invalid internship status transition: " + from + " -> " + to);
        }
    }

    public void assertReason(String reason, String event) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A non-blank reason is required for " + event);
        }
    }

    private boolean sameEntity(Object first, Object second) {
        if (first == second) {
            return true;
        }
        Long firstId = extractId(first);
        return firstId != null && Objects.equals(firstId, extractId(second));
    }

    private Long extractId(Object entity) {
        if (entity instanceof Student student) {
            return student.getId();
        }
        if (entity instanceof Company company) {
            return company.getId();
        }
        return null;
    }
}
