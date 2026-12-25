package com.iit.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.Meeting;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    List<Meeting> findByInternshipId(Long internshipId);

    List<Meeting> findByInternshipIdOrderByScheduledAtDesc(Long internshipId);

    List<Meeting> findByOrganizerId(Long organizerId);
}
