package com.iit.internship.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressSubmission;

public interface ProgressSubmissionRepository extends JpaRepository<ProgressSubmission, Long> {

    List<ProgressSubmission> findByInternshipIdAndStageOrderByAttemptNumberAsc(
            Long internshipId, ProgressStage stage);

    Optional<ProgressSubmission> findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
            Long internshipId, ProgressStage stage);

    Optional<ProgressSubmission> findByInternshipIdAndStageAndAttemptNumber(
            Long internshipId, ProgressStage stage, Integer attemptNumber);

    long countByInternshipIdAndStage(Long internshipId, ProgressStage stage);

    List<ProgressSubmission> findByInternshipId(Long internshipId);

    List<ProgressSubmission> findByInternshipIdOrderByStageAscAttemptNumberAsc(Long internshipId);

    /** Locks the attempt row until the end of the decision transaction. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ProgressSubmission s where s.id = :id")
    Optional<ProgressSubmission> findByIdForUpdate(@Param("id") Long id);
}
