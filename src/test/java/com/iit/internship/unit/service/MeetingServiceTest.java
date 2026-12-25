package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.supervision;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.dto.request.MeetingCreateRequest;
import com.iit.internship.dto.request.MeetingUpdateRequest;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.MeetingMode;
import com.iit.internship.entity.MeetingStatus;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.mapper.MeetingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.MeetingService;

/**
 * Unit tests for meeting management. Repositories and identity are mocked; the
 * mapper and all access decisions are the real production code. No Spring
 * transaction proxy is present, so update/cancel checks use the in-memory
 * entity state rather than JPA dirty checking.
 */
class MeetingServiceTest {

    private MeetingRepository meetingRepository;
    private InternshipRepository internshipRepository;
    private TeacherRepository teacherRepository;
    private CurrentUserProvider currentUserProvider;
    private MeetingService service;

    private Student student;
    private Teacher teacher;
    private Internship internship;
    private Meeting meeting;

    @BeforeEach
    void setUp() {
        meetingRepository = mock(MeetingRepository.class);
        internshipRepository = mock(InternshipRepository.class);
        teacherRepository = mock(TeacherRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);
        service = new MeetingService(
                meetingRepository, internshipRepository, teacherRepository,
                currentUserProvider, new MeetingMapper());

        student = student(1);
        teacher = teacher(2);
        internship = internship(10, student, InternshipStatus.IN_PROGRESS,
                InternshipType.PFE, InternshipLocation.UNIVERSITY);
        internship.setSupervision(supervision(6, student, teacher));
        meeting = new Meeting(
                internship, teacher, LocalDateTime.of(2026, 4, 10, 10, 0),
                45, MeetingMode.VIDEO, MeetingStatus.PLANNED);
        meeting.setId(50L);
        meeting.setLocationOrLink("https://meet.test/room");
        meeting.setAgenda("Suivi");

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
    }

    private static MeetingCreateRequest createRequest() {
        return new MeetingCreateRequest(
                LocalDateTime.of(2026, 5, 5, 14, 30),
                60,
                MeetingMode.IN_PERSON,
                "Salle A",
                "Avancement");
    }

    private static MeetingUpdateRequest updateRequest() {
        return new MeetingUpdateRequest(
                LocalDateTime.of(2026, 6, 6, 9, 0),
                30,
                MeetingMode.PHONE,
                "+216000000",
                "Nouvel ordre du jour");
    }

    @Test
    void createForCurrentTeacher_persistsPlannedMeetingForAssignedInternship() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(meetingRepository.save(any(Meeting.class))).thenAnswer(invocation -> {
            Meeting saved = invocation.getArgument(0);
            saved.setId(50L);
            return saved;
        });

        var response = service.createForCurrentTeacher(10L, createRequest());

        assertThat(response.getId()).isEqualTo(50L);
        assertThat(response.getStatus()).isEqualTo(MeetingStatus.PLANNED);
        assertThat(response.getOrganizerId()).isEqualTo(2L);
        assertThat(response.getOrganizerEmail()).isEqualTo("user2@test.local");
        assertThat(response.getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 5, 5, 14, 30));
        assertThat(response.getDurationMinutes()).isEqualTo(60);
        assertThat(response.getMode()).isEqualTo(MeetingMode.IN_PERSON);

        ArgumentCaptor<Meeting> captor = ArgumentCaptor.forClass(Meeting.class);
        verify(meetingRepository).save(captor.capture());
        assertThat(captor.getValue().getInternship()).isSameAs(internship);
        assertThat(captor.getValue().getOrganizer()).isSameAs(teacher);
    }

    @Test
    void createForCurrentTeacher_rejectsNonTeacherAndUnassignedTeacher() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.createForCurrentTeacher(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(3, Role.SUPERVISOR_TEACHER));
        assertThatThrownBy(() -> service.createForCurrentTeacher(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void createForCurrentTeacher_reportsMissingInternshipOrTeacherProfile() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createForCurrentTeacher(10L, createRequest()))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Internship not found");

        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(teacherRepository.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createForCurrentTeacher(10L, createRequest()))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Teacher not found");
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void listByInternshipForCurrentUser_allowsAssignedTeacherAndOwnerStudent() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(meetingRepository.findByInternshipIdOrderByScheduledAtDesc(10L))
                .thenReturn(List.of(meeting));

        assertThat(service.listByInternshipForCurrentUser(10L))
                .hasSize(1)
                .extracting("id")
                .containsExactly(50L);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        assertThat(service.listByInternshipForCurrentUser(10L)).hasSize(1);
        verify(meetingRepository, org.mockito.Mockito.times(2))
                .findByInternshipIdOrderByScheduledAtDesc(10L);
    }

    @Test
    void listByInternshipForCurrentUser_rejectsOtherRoles() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThatThrownBy(() -> service.listByInternshipForCurrentUser(10L))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        assertThatThrownBy(() -> service.listByInternshipForCurrentUser(10L))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(99, Role.STUDENT));
        assertThatThrownBy(() -> service.listByInternshipForCurrentUser(10L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("own internship");
    }

    @Test
    void getByIdForCurrentUser_allowsOwnerStudentAndRejectsForeignTeacher() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        assertThat(service.getByIdForCurrentUser(50L).getAgenda()).isEqualTo("Suivi");

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(3, Role.SUPERVISOR_TEACHER));
        assertThatThrownBy(() -> service.getByIdForCurrentUser(50L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getByIdForCurrentUser_reportsMissingMeetingAndNullId() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getByIdForCurrentUser(50L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Meeting not found");

        assertThatThrownBy(() -> service.getByIdForCurrentUser(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Meeting id is required");
    }

    @Test
    void updateForCurrentTeacher_changesFieldsWithoutCallingSave() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));

        var response = service.updateForCurrentTeacher(50L, updateRequest());

        assertThat(response.getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 6, 6, 9, 0));
        assertThat(response.getDurationMinutes()).isEqualTo(30);
        assertThat(response.getMode()).isEqualTo(MeetingMode.PHONE);
        assertThat(response.getLocationOrLink()).isEqualTo("+216000000");
        assertThat(response.getAgenda()).isEqualTo("Nouvel ordre du jour");
        assertThat(meeting.getStatus()).isEqualTo(MeetingStatus.PLANNED);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void updateForCurrentTeacher_rejectsCancelledMeetingAndOtherRoles() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));
        meeting.setStatus(MeetingStatus.CANCELLED);

        assertThatThrownBy(() -> service.updateForCurrentTeacher(50L, updateRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cancelled");

        meeting.setStatus(MeetingStatus.PLANNED);
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        assertThatThrownBy(() -> service.updateForCurrentTeacher(50L, updateRequest()))
                .isInstanceOf(AccessDeniedException.class);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void cancelForCurrentTeacher_marksCancelledWithoutCallingSave() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));

        var response = service.cancelForCurrentTeacher(50L);

        assertThat(response.getStatus()).isEqualTo(MeetingStatus.CANCELLED);
        assertThat(meeting.getStatus()).isEqualTo(MeetingStatus.CANCELLED);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void cancelForCurrentTeacher_rejectsSecondCancellation() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));
        meeting.setStatus(MeetingStatus.CANCELLED);

        assertThatThrownBy(() -> service.cancelForCurrentTeacher(50L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already cancelled");
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void cancelForCurrentTeacher_rejectsUnassignedTeacherAndStudent() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.of(meeting));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(3, Role.SUPERVISOR_TEACHER));
        assertThatThrownBy(() -> service.cancelForCurrentTeacher(50L))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        assertThatThrownBy(() -> service.cancelForCurrentTeacher(50L))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(meeting.getStatus()).isEqualTo(MeetingStatus.PLANNED);
    }

    @Test
    void cancelForCurrentTeacher_reportsMissingMeeting() {
        when(meetingRepository.findById(50L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelForCurrentTeacher(50L))
                .isInstanceOf(NoSuchElementException.class);
    }
}
