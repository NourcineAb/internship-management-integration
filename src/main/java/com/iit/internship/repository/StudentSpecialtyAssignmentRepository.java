package com.iit.internship.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.iit.internship.entity.StudentSpecialtyAssignment;

public interface StudentSpecialtyAssignmentRepository
        extends JpaRepository<StudentSpecialtyAssignment, Long> {

    /**
     * Assignments of the student whose validity period covers the whole
     * internship period. The newest assignment wins when several overlap.
     */
    @Query("""
            select assignment
            from StudentSpecialtyAssignment assignment
            where assignment.student.id = :studentId
              and assignment.startDate <= :startDate
              and (assignment.endDate is null or assignment.endDate >= :endDate)
            order by assignment.startDate desc, assignment.id desc
            """)
    List<StudentSpecialtyAssignment> findCovering(
            @Param("studentId") Long studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
