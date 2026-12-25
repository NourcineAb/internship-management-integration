package com.iit.internship.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.response.AssignedStudentResponse;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.User;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.security.CurrentUserProvider;

/**
 * Read operations scoped to the authenticated supervisor teacher.
 *
 * <p>The teacher is always identified from {@link CurrentUserProvider}; no
 * teacher id supplied by a client is used for access control. Assignment
 * history is never filtered by an implicit "current" academic year: the year
 * filter is optional and, when present, is applied exactly.
 */
@Service
@Transactional(readOnly = true)
public class TeacherService {

    private final SupervisionAssignmentRepository supervisionAssignmentRepository;
    private final CurrentUserProvider currentUserProvider;

    public TeacherService(
            SupervisionAssignmentRepository supervisionAssignmentRepository,
            CurrentUserProvider currentUserProvider) {
        this.supervisionAssignmentRepository = supervisionAssignmentRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<AssignedStudentResponse> listAssignedStudents(Integer academicYear) {
        currentUserProvider.requireRole(Role.SUPERVISOR_TEACHER);
        Long teacherUserId = currentUserProvider.requireUserId();

        List<SupervisionAssignment> assignments = academicYear == null
                ? supervisionAssignmentRepository
                        .findByTeacherUserIdOrderByAcademicYearDescIdDesc(teacherUserId)
                : supervisionAssignmentRepository
                        .findByTeacherUserIdAndAcademicYearOrderByIdDesc(teacherUserId, academicYear);

        return assignments.stream().map(this::toResponse).toList();
    }

    private AssignedStudentResponse toResponse(SupervisionAssignment assignment) {
        Student student = assignment.getStudent();
        User user = student == null ? null : student.getUser();
        return new AssignedStudentResponse(
                student == null ? null : student.getId(),
                student == null ? null : student.getStudentNumber(),
                user == null ? null : user.getFirstName(),
                user == null ? null : user.getLastName(),
                student == null ? null : student.getProgram(),
                student == null ? null : student.getYearOfStudy(),
                assignment.getAcademicYear(),
                assignment.getAssignedAt());
    }
}
