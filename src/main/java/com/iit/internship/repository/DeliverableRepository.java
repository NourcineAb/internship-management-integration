package com.iit.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.DeliverableType;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

    List<Deliverable> findByInternshipId(Long internshipId);

    List<Deliverable> findByInternshipIdAndType(Long internshipId, DeliverableType type);

    List<Deliverable> findByProgressSubmissionId(Long progressSubmissionId);
}
