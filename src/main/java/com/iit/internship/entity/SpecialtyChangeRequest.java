package com.iit.internship.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Append-only student request to change specialty. Only an approval applies
 * the change; a rejection is recorded without modifying the assignment history.
 */
@Entity
@Table(
        name = "specialty_change_requests",
        indexes = {
                @Index(name = "idx_specialty_change_requests_student", columnList = "student_id"),
                @Index(name = "idx_specialty_change_requests_status", columnList = "status")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SpecialtyChangeRequest {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "specialty_change_requests_seq")
    @SequenceGenerator(
            name = "specialty_change_requests_seq",
            sequenceName = "specialty_change_requests_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_specialty_id", nullable = false)
    private Specialty requestedSpecialty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_assignment_id")
    private StudentSpecialtyAssignment currentAssignment;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "requested_effective_date", nullable = false)
    private LocalDate requestedEffectiveDate;

    @Column(name = "reason", nullable = false, length = 2000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SpecialtyChangeRequestStatus status = SpecialtyChangeRequestStatus.PENDING;

    @CreationTimestamp
    @Column(name = "submitted_at", updatable = false)
    private Instant submittedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by_user_id")
    private User decidedBy;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "decision_comment", length = 2000)
    private String decisionComment;

    public SpecialtyChangeRequest(
            Student student,
            Specialty requestedSpecialty,
            StudentSpecialtyAssignment currentAssignment,
            Integer academicYear,
            LocalDate requestedEffectiveDate,
            String reason) {
        this.student = student;
        this.requestedSpecialty = requestedSpecialty;
        this.currentAssignment = currentAssignment;
        this.academicYear = academicYear;
        this.requestedEffectiveDate = requestedEffectiveDate;
        this.reason = reason;
        this.status = SpecialtyChangeRequestStatus.PENDING;
    }
}
