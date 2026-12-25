package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.supervision;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.dto.response.AssignedStudentResponse;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.TeacherService;

/**
 * Unit tests for TeacherService focusing on assigned student consultation.
 * All repositories and identity providers are mocked.
 */
class TeacherServiceTest {

    private SupervisionAssignmentRepository supervisionAssignmentRepository;
    private CurrentUserProvider currentUserProvider;
    private TeacherService service;

    private com.iit.internship.entity.User teacherUser;
    private com.iit.internship.entity.Teacher teacher;
    private com.iit.internship.entity.Student student;
    private SupervisionAssignment assignment2026;
    private SupervisionAssignment assignment2025;

    @BeforeEach
    void setUp() {
        supervisionAssignmentRepository = mock(SupervisionAssignmentRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);
        service = new TeacherService(supervisionAssignmentRepository, currentUserProvider);

        teacherUser = user(2, Role.SUPERVISOR_TEACHER);
        teacher = teacher(2);
        student = student(1);
        student.setYearOfStudy(1);

        assignment2026 = supervision(1, student, teacher);
        assignment2025 = supervision(2, student, teacher);
        assignment2025.setAcademicYear(2025);
    }

    @Test
    void listAssignedStudents_returnsAllWhenNoYearFilter() {
        when(currentUserProvider.requireRole(Role.SUPERVISOR_TEACHER)).thenReturn(Role.SUPERVISOR_TEACHER);
        when(currentUserProvider.requireUserId()).thenReturn(2L);
        when(supervisionAssignmentRepository.findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L))
                .thenReturn(List.of(assignment2026, assignment2025));

        List<AssignedStudentResponse> responses = service.listAssignedStudents(null);

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getAcademicYear()).isEqualTo(2026);
        assertThat(responses.get(1).getAcademicYear()).isEqualTo(2025);
        assertThat(responses.get(0).getStudentNumber()).isEqualTo("STU-1");
        assertThat(responses.get(0).getFirstName()).isEqualTo("First");
        assertThat(responses.get(0).getLastName()).isEqualTo("Last");
        assertThat(responses.get(0).getYearOfStudy()).isEqualTo(1);
        verify(supervisionAssignmentRepository).findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L);
    }

    @Test
    void listAssignedStudents_returnsFilteredByYear() {
        when(currentUserProvider.requireRole(Role.SUPERVISOR_TEACHER)).thenReturn(Role.SUPERVISOR_TEACHER);
        when(currentUserProvider.requireUserId()).thenReturn(2L);
        when(supervisionAssignmentRepository.findByTeacherUserIdAndAcademicYearOrderByIdDesc(2L, 2026))
                .thenReturn(List.of(assignment2026));

        List<AssignedStudentResponse> responses = service.listAssignedStudents(2026);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getAcademicYear()).isEqualTo(2026);
        verify(supervisionAssignmentRepository).findByTeacherUserIdAndAcademicYearOrderByIdDesc(2L, 2026);
    }

    @Test
    void listAssignedStudents_returnsEmptyWhenNoAssignments() {
        when(currentUserProvider.requireRole(Role.SUPERVISOR_TEACHER)).thenReturn(Role.SUPERVISOR_TEACHER);
        when(currentUserProvider.requireUserId()).thenReturn(2L);
        when(supervisionAssignmentRepository.findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L))
                .thenReturn(List.of());

        List<AssignedStudentResponse> responses = service.listAssignedStudents(null);

        assertThat(responses).isEmpty();
        verify(supervisionAssignmentRepository).findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L);
    }

    @Test
    void listAssignedStudents_deniesNonTeacher() {
        when(currentUserProvider.requireRole(Role.SUPERVISOR_TEACHER))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThatThrownBy(() -> service.listAssignedStudents(null))
                .isInstanceOf(AccessDeniedException.class);

        verify(supervisionAssignmentRepository, never()).findByTeacherUserIdOrderByAcademicYearDescIdDesc(any());
    }
}
