package com.iit.internship.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
 * Student profile. Shares its primary key with the owning {@link User}.
 */
@Entity
@Table(
        name = "students",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_students_student_number",
                columnNames = "student_number"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Student {

    @EqualsAndHashCode.Include
    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @Column(name = "student_number", nullable = false, length = 50)
    private String studentNumber;

    @Column(name = "program", length = 150)
    private String program;

    @Column(name = "year_of_study")
    private Integer yearOfStudy;

    @Column(name = "phone", length = 30)
    private String phone;

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<Internship> internships = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<SupervisionAssignment> supervisionAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<StudentSpecialtyAssignment> specialtyAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<SpecialtyChangeRequest> specialtyChangeRequests = new ArrayList<>();

    public Student(User user, String studentNumber) {
        this.user = user;
        this.studentNumber = studentNumber;
    }
}
