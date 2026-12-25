package com.iit.internship.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Explicit assignment of a teacher to a student for a given academic year.
 */
@Entity
@Table(
        name = "supervision_assignments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_supervision_assignment_student_teacher_year",
                columnNames = { "student_id", "teacher_id", "academic_year" }),
        indexes = {
                @Index(name = "idx_supervision_assignments_teacher", columnList = "teacher_id"),
                @Index(name = "idx_supervision_assignments_year", columnList = "academic_year")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SupervisionAssignment {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "supervision_assignments_seq")
    @SequenceGenerator(
            name = "supervision_assignments_seq",
            sequenceName = "supervision_assignments_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @OneToMany(mappedBy = "supervision", fetch = FetchType.LAZY)
    private List<Internship> internships = new ArrayList<>();

    public SupervisionAssignment(Student student, Teacher teacher, Integer academicYear, Instant assignedAt) {
        this.student = student;
        this.teacher = teacher;
        this.academicYear = academicYear;
        this.assignedAt = assignedAt;
    }
}
