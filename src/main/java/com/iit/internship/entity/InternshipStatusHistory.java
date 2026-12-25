package com.iit.internship.entity;

import java.time.Instant;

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
 * Append-only audit record of an internship status transition. Historical
 * records are never deleted or cascade-deleted with the internship.
 */
@Entity
@Table(
        name = "internship_status_histories",
        indexes = {
                @Index(name = "idx_internship_status_histories_internship", columnList = "internship_id"),
                @Index(name = "idx_internship_status_histories_occurred", columnList = "occurred_at")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InternshipStatusHistory {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "internship_status_histories_seq")
    @SequenceGenerator(
            name = "internship_status_histories_seq",
            sequenceName = "internship_status_histories_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private InternshipStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private InternshipStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private InternshipStatusChangeType eventType;

    @Column(name = "reason", length = 2000)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id")
    private User actor;

    @CreationTimestamp
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    public InternshipStatusHistory(
            Internship internship,
            InternshipStatus fromStatus,
            InternshipStatus toStatus,
            InternshipStatusChangeType eventType,
            String reason,
            User actor) {
        this.internship = internship;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.eventType = eventType;
        this.reason = reason;
        this.actor = actor;
    }
}
