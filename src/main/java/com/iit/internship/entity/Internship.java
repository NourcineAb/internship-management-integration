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

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Core internship aggregate. Historical internships are never deleted by
 * cascading from the student; they remain in the database as records.
 *
 * <p>The academic supervisor is not stored directly on this entity: it is
 * reached through {@code supervision.getTeacher()}. The
 * {@link SupervisionAssignment} referenced here must belong to the same
 * {@link Student} as this internship.
 *
 * <p>Approved type/location/supervision matrix, to be enforced in the service layer:
 * <ol>
 *   <li>INITIAL + COMPANY: company required; industrial supervisor required; academic assignment forbidden.</li>
 *   <li>INITIAL + UNIVERSITY: company forbidden; industrial supervisor forbidden; academic assignment required.</li>
 *   <li>PERFECTIONNEMENT + COMPANY: company required; industrial supervisor required; academic assignment forbidden.</li>
 *   <li>PERFECTIONNEMENT + UNIVERSITY: company forbidden; industrial supervisor forbidden; academic assignment required.</li>
 *   <li>PFA + COMPANY: company required; both industrial supervisor and academic assignment required.</li>
 *   <li>PFA + UNIVERSITY: company forbidden; industrial supervisor forbidden; academic assignment required.</li>
 *   <li>PFE + COMPANY: company required; both industrial supervisor and academic assignment required.</li>
 *   <li>PFE + UNIVERSITY: company forbidden; industrial supervisor forbidden; academic assignment required.</li>
 * </ol>
 *
 * <p>Additional invariants: IndustrialSupervisor.company must match Internship.company;
 * the academic assignment student must match Internship.student; the academic supervisor
 * is sourced exclusively from {@code supervision.getTeacher()} and every Teacher in this
 * application is an IIT teacher. The referenced StudentSpecialtyAssignment is the
 * specialty snapshot applicable when the internship was created and must belong to the
 * same student and cover the internship dates.
 */
@Entity
@Table(
        name = "internships",
        indexes = {
                @Index(name = "idx_internships_student", columnList = "student_id"),
                @Index(name = "idx_internships_student_specialty_assignment",
                        columnList = "student_specialty_assignment_id"),
                @Index(name = "idx_internships_company", columnList = "company_id"),
                @Index(name = "idx_internships_supervision", columnList = "supervision_id"),
                @Index(name = "idx_internships_industrial_supervisor", columnList = "industrial_supervisor_id"),
                @Index(name = "idx_internships_type_location", columnList = "type, location"),
                @Index(name = "idx_internships_status", columnList = "status")
        },
        check = @CheckConstraint(name = "chk_internships_dates", constraint = "end_date >= start_date"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Internship {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "internships_seq")
    @SequenceGenerator(name = "internships_seq", sequenceName = "internships_seq", allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private InternshipStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private InternshipType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "location", nullable = false, length = 20)
    private InternshipLocation location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    /** Optional immutable specialty snapshot applicable when this internship was created. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_specialty_assignment_id")
    private StudentSpecialtyAssignment studentSpecialtyAssignment;

    /** Optional: PFA internships may take place at the university. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    /** Academic assignment; {@code supervision.getTeacher()} is the academic supervisor. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervision_id")
    private SupervisionAssignment supervision;

    /** Industrial supervisor; required/forbidden combinations are service-layer rules. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industrial_supervisor_id")
    private IndustrialSupervisor industrialSupervisor;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<ProgressSubmission> progressSubmissions = new ArrayList<>();

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<Deliverable> deliverables = new ArrayList<>();

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<Meeting> meetings = new ArrayList<>();

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<InternshipStatusHistory> statusHistories = new ArrayList<>();

    public Internship(String title, LocalDate startDate, LocalDate endDate, Student student, Company company,
            InternshipType type, InternshipLocation location) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.student = student;
        this.company = company;
        this.type = type;
        this.location = location;
    }

    public Internship(String title, LocalDate startDate, LocalDate endDate, Student student, Company company,
            InternshipType type, InternshipLocation location, IndustrialSupervisor industrialSupervisor) {
        this(title, startDate, endDate, student, company, type, location);
        this.industrialSupervisor = industrialSupervisor;
    }
}
