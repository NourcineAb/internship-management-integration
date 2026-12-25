package com.iit.internship.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.request.MeetingUpdateRequest;
import com.iit.internship.dto.response.MeetingResponse;
import com.iit.internship.service.MeetingService;

import jakarta.validation.Valid;

/**
 * REST entry point for meeting operations by id.
 */
@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

    private final MeetingService meetingService;

    public MeetingController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    /** Supervisor teacher of the internship or the owning student can view details. */
    @GetMapping("/{meetingId}")
    public ResponseEntity<MeetingResponse> getMeeting(@PathVariable Long meetingId) {
        return ResponseEntity.ok(meetingService.getByIdForCurrentUser(meetingId));
    }

    /** Supervisor teacher assigned to the internship can update the meeting. */
    @PutMapping("/{meetingId}")
    public ResponseEntity<MeetingResponse> updateMeeting(
            @PathVariable Long meetingId,
            @Valid @RequestBody MeetingUpdateRequest request) {
        return ResponseEntity.ok(meetingService.updateForCurrentTeacher(meetingId, request));
    }

    /** Supervisor teacher assigned to the internship can cancel the meeting (status CANCELLED). */
    @PostMapping("/{meetingId}/cancel")
    public ResponseEntity<MeetingResponse> cancelMeeting(@PathVariable Long meetingId) {
        return ResponseEntity.ok(meetingService.cancelForCurrentTeacher(meetingId));
    }
}
