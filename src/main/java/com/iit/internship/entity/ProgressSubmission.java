package com.iit.internship.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CheckConstraint;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Append-only record of one student submission attempt for an internship stage.
 * A resubmission after rejection inserts a new row instead of updating this one,
 * so every decision, comment, rejection reason and date remains auditable.
 * Decision fields stay null until the academic supervisor examines the attempt.
 */
@Entity
@Table(
        name = "progress_submissions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_progress_submissions_internship_stage_attempt",
                columnNames = { "internship_id", "stage", "attempt_number" }),
        indexes = {
                @Index(name = "idx_progress_submissions_internship_stage",
                        columnList = "internship_id, stage"),
                @Index(name = "idx_progress_submissions_submitted_by", columnList = "submitted_by")
        },
        check = {
                @CheckConstraint(
                        name = "chk_progress_submissions_attempt_number",
                        constraint = "attempt_number >= 1"),
                @CheckConstraint(
                        name = "chk_progress_submissions_percentage",
                        constraint = "progress_percentage between 0 and 100")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProgressSubmission {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "progress_submissions_seq")
    @SequenceGenerator(
            name = "progress_submissions_seq",
            sequenceName = "progress_submissions_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 30)
    private ProgressStage stage;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ProgressStatus status;

    @Column(name = "summary", columnDefinition = "text")
    private String summary;

    @Column(name = "progress_percentage")
    private Integer progressPercentage;

    @Column(name = "reported_at")
    private LocalDate reportedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by")
    private Teacher decidedBy;

    @Column(name = "validator_comment", columnDefinition = "text")
    private String validatorComment;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by", nullable = false)
    private User submittedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "progressSubmission", fetch = FetchType.LAZY)
    private List<Deliverable> deliverables = new ArrayList<>();

    public ProgressSubmission(
            Internship internship,
            ProgressStage stage,
            Integer attemptNumber,
            ProgressStatus status,
            String summary,
            Integer progressPercentage,
            LocalDate reportedAt,
            Instant submittedAt,
            User submittedBy) {
        this.internship = internship;
        this.stage = stage;
        this.attemptNumber = attemptNumber;
        this.status = status;
        this.summary = summary;
        this.progressPercentage = progressPercentage;
        this.reportedAt = reportedAt;
        this.submittedAt = submittedAt;
        this.submittedBy = submittedBy;
    }
}
