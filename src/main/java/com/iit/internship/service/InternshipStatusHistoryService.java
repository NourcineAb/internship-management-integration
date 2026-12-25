package com.iit.internship.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;
import com.iit.internship.entity.User;
import com.iit.internship.repository.InternshipStatusHistoryRepository;

/**
 * Append-only internship status audit trail. The record method requires an
 * existing transaction so the history row is committed with the status change
 * performed by the calling service.
 */
@Service
@Transactional(readOnly = true)
public class InternshipStatusHistoryService {

    private final InternshipStatusHistoryRepository historyRepository;

    public InternshipStatusHistoryService(InternshipStatusHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    private List<InternshipStatusHistory> listByInternshipId(Long internshipId) {
        return historyRepository.findByInternshipId(internshipId);
    }

    List<InternshipStatusHistory> listByInternshipIdOrderByOccurredAtDesc(Long internshipId) {
        return historyRepository.findByInternshipIdOrderByOccurredAtDesc(internshipId);
    }

    private List<InternshipStatusHistory> listByInternshipIdAndEventType(
            Long internshipId,
            InternshipStatusChangeType eventType) {
        return historyRepository.findByInternshipIdAndEventType(internshipId, eventType);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public InternshipStatusHistory record(
            Internship internship,
            InternshipStatus fromStatus,
            InternshipStatus toStatus,
            InternshipStatusChangeType eventType,
            String reason,
            User actor) {
        if (internship == null) {
            throw new IllegalArgumentException("Internship is required for status history");
        }
        if (toStatus == null) {
            throw new IllegalArgumentException("Target status is required for status history");
        }
        if (eventType == null) {
            throw new IllegalArgumentException("Event type is required for status history");
        }
        if ((eventType == InternshipStatusChangeType.REJECT
                || eventType == InternshipStatusChangeType.CANCEL)
                && (reason == null || reason.isBlank())) {
            throw new IllegalArgumentException("Reason is required for REJECT and CANCEL events");
        }

        InternshipStatusHistory history = new InternshipStatusHistory(
                internship, fromStatus, toStatus, eventType, reason, actor);
        return historyRepository.save(history);
    }
}
