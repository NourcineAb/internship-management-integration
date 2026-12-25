package com.iit.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;

public interface InternshipStatusHistoryRepository extends JpaRepository<InternshipStatusHistory, Long> {

    List<InternshipStatusHistory> findByInternshipId(Long internshipId);

    List<InternshipStatusHistory> findByInternshipIdOrderByOccurredAtDesc(Long internshipId);

    List<InternshipStatusHistory> findByInternshipIdAndEventType(
            Long internshipId,
            InternshipStatusChangeType eventType);
}
