package com.iit.internship.dto.response;

import java.time.Instant;
import java.time.LocalDate;

import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Internship view exposed by the REST API. Every relation is reduced to scalar
 * ids/labels: no JPA entity, collection or lazy proxy is serialized.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipResponse {

    private Long id;

    private String title;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private InternshipStatus status;

    private InternshipType type;

    private InternshipLocation location;

    private Long studentId;

    private Long specialtyId;

    private String specialtyCode;

    private String specialtyName;

    private Integer specialtyAcademicYear;

    private Long companyId;

    private String companyName;

    private String companyRegistrationNumber;

    private Long supervisionId;

    private Long teacherId;

    private String teacherFirstName;

    private String teacherLastName;

    private String teacherEmail;

    private Long industrialSupervisorId;

    private String industrialSupervisorName;

    private String industrialSupervisorEmail;

    private Instant createdAt;

    private Instant updatedAt;
}
