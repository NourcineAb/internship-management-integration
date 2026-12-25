package com.iit.internship.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.MeetingCreateRequest;
import com.iit.internship.dto.request.MeetingUpdateRequest;
import com.iit.internship.dto.response.MeetingResponse;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.MeetingStatus;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Teacher;
import com.iit.internship.mapper.MeetingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;

@Service
@Transactional(readOnly = true)
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final InternshipRepository internshipRepository;
    private final TeacherRepository teacherRepository;
    private final CurrentUserProvider currentUserProvider;
    private final MeetingMapper meetingMapper;

    public MeetingService(
            MeetingRepository meetingRepository,
            InternshipRepository internshipRepository,
            TeacherRepository teacherRepository,
            CurrentUserProvider currentUserProvider,
            MeetingMapper meetingMapper) {
        this.meetingRepository = meetingRepository;
        this.internshipRepository = internshipRepository;
        this.teacherRepository = teacherRepository;
        this.currentUserProvider = currentUserProvider;
        this.meetingMapper = meetingMapper;
    }

    @Transactional
    public MeetingResponse createForCurrentTeacher(Long internshipId, MeetingCreateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        if (principal.getRole() != Role.SUPERVISOR_TEACHER) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only a supervisor teacher can create a meeting");
        }
        Internship internship = requireInternship(internshipId);
        assertTeacherAssigned(principal, internship);

        Teacher organizer = teacherRepository.findById(principal.getUserId())
                .orElseThrow(() -> new NoSuchElementException("Teacher not found: " + principal.getUserId()));

        Meeting meeting = new Meeting(
                internship,
                organizer,
                request.getScheduledAt(),
                request.getDurationMinutes(),
                request.getMode(),
                MeetingStatus.PLANNED);
        meeting.setLocationOrLink(request.getLocationOrLink());
        meeting.setAgenda(request.getAgenda());

        Meeting saved = meetingRepository.save(meeting);
        return meetingMapper.toResponse(saved);
    }

    public List<MeetingResponse> listByInternshipForCurrentUser(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireInternship(internshipId);
        assertCanReadMeetings(principal, internship);
        return meetingMapper.toResponses(
                meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internshipId));
    }

    public MeetingResponse getByIdForCurrentUser(Long meetingId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Meeting meeting = requireMeeting(meetingId);
        assertCanReadMeetings(principal, meeting.getInternship());
        return meetingMapper.toResponse(meeting);
    }

    @Transactional
    public MeetingResponse updateForCurrentTeacher(Long meetingId, MeetingUpdateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        if (principal.getRole() != Role.SUPERVISOR_TEACHER) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only a supervisor teacher can update a meeting");
        }
        Meeting meeting = requireMeeting(meetingId);
        assertTeacherAssigned(principal, meeting.getInternship());
        if (meeting.getStatus() == MeetingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot update a cancelled meeting");
        }

        meeting.setScheduledAt(request.getScheduledAt());
        meeting.setDurationMinutes(request.getDurationMinutes());
        meeting.setMode(request.getMode());
        meeting.setLocationOrLink(request.getLocationOrLink());
        meeting.setAgenda(request.getAgenda());

        return meetingMapper.toResponse(meeting);
    }

    @Transactional
    public MeetingResponse cancelForCurrentTeacher(Long meetingId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        if (principal.getRole() != Role.SUPERVISOR_TEACHER) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only a supervisor teacher can cancel a meeting");
        }
        Meeting meeting = requireMeeting(meetingId);
        assertTeacherAssigned(principal, meeting.getInternship());

        if (meeting.getStatus() == MeetingStatus.CANCELLED) {
            throw new IllegalStateException("Meeting is already cancelled");
        }
        meeting.setStatus(MeetingStatus.CANCELLED);
        return meetingMapper.toResponse(meeting);
    }

    private void assertCanReadMeetings(ApplicationUserPrincipal principal, Internship internship) {
        Role role = principal.getRole();
        if (role == null) {
            throw new org.springframework.security.access.AccessDeniedException("A fully identified authenticated user is required");
        }
        if (role == Role.SUPERVISOR_TEACHER) {
            assertTeacherAssigned(principal, internship);
            return;
        }
        if (role == Role.STUDENT) {
            if (internship == null || internship.getStudent() == null
                    || internship.getStudent().getId() == null
                    || !internship.getStudent().getId().equals(principal.getUserId())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "A student may only access meetings of their own internship");
            }
            return;
        }
        // ADMIN and INDUSTRIAL_SUPERVISOR: not allowed per requirements
        throw new org.springframework.security.access.AccessDeniedException(
                "Not authorized to access meetings");
    }

    private void assertTeacherAssigned(ApplicationUserPrincipal principal, Internship internship) {
        if (internship == null
                || internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null
                || internship.getSupervision().getTeacher().getId() == null
                || !internship.getSupervision().getTeacher().getId().equals(principal.getUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "A supervisor teacher may only manage meetings of assigned internships");
        }
    }

    private Internship requireInternship(Long internshipId) {
        if (internshipId == null) {
            throw new IllegalArgumentException("Internship id is required");
        }
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + internshipId));
    }

    private Meeting requireMeeting(Long meetingId) {
        if (meetingId == null) {
            throw new IllegalArgumentException("Meeting id is required");
        }
        return meetingRepository.findById(meetingId)
                .orElseThrow(() -> new NoSuchElementException("Meeting not found: " + meetingId));
    }
}
