package com.iit.internship.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    List<Internship> findByStudentId(Long studentId);

    /** Deterministic, role-scoped listings for the secured REST API. */
    List<Internship> findAllByOrderByIdAsc();

    List<Internship> findByStudentIdOrderByIdAsc(Long studentId);

    /** Teacher.id == User.id, so this filter is keyed by the authenticated user id. */
    List<Internship> findBySupervisionTeacherIdOrderByIdAsc(Long teacherId);

    /** Matched by the linked user id, never by IndustrialSupervisor.id. */
    List<Internship> findByIndustrialSupervisorUserIdOrderByIdAsc(Long userId);

    List<Internship> findByStudentSpecialtyAssignmentId(Long assignmentId);

    List<Internship> findByCompanyId(Long companyId);

    List<Internship> findByStatus(InternshipStatus status);

    List<Internship> findByType(InternshipType type);

    List<Internship> findByLocation(InternshipLocation location);

    List<Internship> findBySupervisionId(Long supervisionId);

    List<Internship> findByIndustrialSupervisorId(Long industrialSupervisorId);

    /** Locks the internship row so concurrent submissions cannot reuse an attempt number. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Internship i where i.id = :id")
    Optional<Internship> findByIdForUpdate(@Param("id") Long id);
}
