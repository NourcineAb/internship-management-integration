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
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Industrial supervisor employed by a {@link Company}. This entity replaces the
 * former free-text company supervisor fields on {@link Internship}.
 *
 * <p>Service-layer rule to implement later: the company of a supervisor
 * assigned to an internship must match the internship's company.
 */
@Entity
@Table(
        name = "industrial_supervisors",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_industrial_supervisors_user_id",
                columnNames = "user_id"),
        indexes = {
                @Index(name = "idx_industrial_supervisors_company", columnList = "company_id"),
                @Index(name = "idx_industrial_supervisors_email", columnList = "email")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IndustrialSupervisor {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "industrial_supervisors_seq")
    @SequenceGenerator(
            name = "industrial_supervisors_seq",
            sequenceName = "industrial_supervisors_seq",
            allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "position", length = 150)
    private String position;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "industrialSupervisor", fetch = FetchType.LAZY)
    private List<Internship> internships = new ArrayList<>();

    public IndustrialSupervisor(String name, Company company) {
        this.name = name;
        this.company = company;
    }

    public IndustrialSupervisor(String name, String email, String phone, String position, Company company) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.position = position;
        this.company = company;
    }
}
