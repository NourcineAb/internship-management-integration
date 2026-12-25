package com.iit.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByInternshipId(Long internshipId);

    /** Deterministic read order for the secured REST listing. */
    List<Observation> findByInternshipIdOrderByCreatedAtDesc(Long internshipId);

    /** Deterministic read order for observations authored by one supervisor user. */
    List<Observation> findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(
            Long internshipId, Long authorId);

    List<Observation> findByMeetingId(Long meetingId);
}
