package com.iit.internship.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Supervisor teacher profile. Shares its primary key with the owning {@link User}.
 */
@Entity
@Table(name = "teachers")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Teacher {

    @EqualsAndHashCode.Include
    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "title", length = 30)
    private AcademicTitle title;

    @Column(name = "department", length = 150)
    private String department;

    @Column(name = "office", length = 100)
    private String office;

    @Column(name = "phone", length = 30)
    private String phone;

    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    private List<SupervisionAssignment> supervisionAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "organizer", fetch = FetchType.LAZY)
    private List<Meeting> organizedMeetings = new ArrayList<>();

    @OneToMany(mappedBy = "decidedBy", fetch = FetchType.LAZY)
    private List<ProgressSubmission> decidedProgressSubmissions = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "teacher_specialties",
            joinColumns = @JoinColumn(name = "teacher_id"),
            inverseJoinColumns = @JoinColumn(name = "specialty_id"),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_teacher_specialties_teacher_specialty",
                    columnNames = { "teacher_id", "specialty_id" }))
    private Set<Specialty> specialties = new HashSet<>();

    public Teacher(User user) {
        this.user = user;
    }
}
