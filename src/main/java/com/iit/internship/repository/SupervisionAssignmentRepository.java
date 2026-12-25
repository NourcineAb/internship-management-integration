package com.iit.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.SupervisionAssignment;

public interface SupervisionAssignmentRepository extends JpaRepository<SupervisionAssignment, Long> {

    List<SupervisionAssignment> findByStudentIdAndAcademicYear(Long studentId, Integer academicYear);

    List<SupervisionAssignment> findByStudentIdOrderByAcademicYearDescIdDesc(Long studentId);

    List<SupervisionAssignment> findByTeacherId(Long teacherId);

    boolean existsByStudentIdAndTeacherIdAndAcademicYear(
            Long studentId, Long teacherId, Integer academicYear);

    /** Uses teacher.user.id, so no id equality between User and Teacher is assumed. */
    List<SupervisionAssignment> findByTeacherUserIdOrderByAcademicYearDescIdDesc(Long teacherUserId);

    /** Uses teacher.user.id, so no id equality between User and Teacher is assumed. */
    List<SupervisionAssignment> findByTeacherUserIdAndAcademicYearOrderByIdDesc(
            Long teacherUserId, Integer academicYear);
}
