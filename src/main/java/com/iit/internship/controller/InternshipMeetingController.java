package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.request.MeetingCreateRequest;
import com.iit.internship.dto.response.MeetingResponse;
import com.iit.internship.service.MeetingService;

import jakarta.validation.Valid;

/**
 * REST entry point for meetings nested under an internship.
 */
@RestController
@RequestMapping("/api/internships/{internshipId}/meetings")
public class InternshipMeetingController {

    private final MeetingService meetingService;

    public InternshipMeetingController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    /** Teacher assigned to the internship creates a meeting (PLANNED). */
    @PostMapping
    public ResponseEntity<MeetingResponse> createMeeting(
            @PathVariable Long internshipId,
            @Valid @RequestBody MeetingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(meetingService.createForCurrentTeacher(internshipId, request));
    }

    /** Supervisor teacher of the internship or the owning student can list meetings. */
    @GetMapping
    public ResponseEntity<List<MeetingResponse>> listMeetings(@PathVariable Long internshipId) {
        return ResponseEntity.ok(meetingService.listByInternshipForCurrentUser(internshipId));
    }
}
