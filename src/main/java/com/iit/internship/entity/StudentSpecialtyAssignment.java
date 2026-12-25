package com.iit.internship.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Append-only record of the specialty assigned to a student for a period.
 * A null end date marks the current, open assignment.
 */
@Entity
@Table(
        name = "student_specialty_assignments",
        indexes = {
                @Index(name = "idx_student_specialty_assignments_student", columnList = "student_id"),
                @Index(name = "idx_student_specialty_assignments_specialty", columnList = "specialty_id")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StudentSpecialtyAssignment {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "student_specialty_assignments_seq")
    @SequenceGenerator(
            name = "student_specialty_assignments_seq",
            sequenceName = "student_specialty_assignments_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "specialty_id", nullable = false)
    private Specialty specialty;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public StudentSpecialtyAssignment(
            Student student,
            Specialty specialty,
            Integer academicYear,
            LocalDate startDate) {
        this.student = student;
        this.specialty = specialty;
        this.academicYear = academicYear;
        this.startDate = startDate;
    }
}
