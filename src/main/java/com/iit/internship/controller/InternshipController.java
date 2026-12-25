package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.request.InternshipCreateRequest;
import com.iit.internship.dto.request.InternshipReasonRequest;
import com.iit.internship.dto.request.InternshipUpdateRequest;
import com.iit.internship.dto.response.InternshipResponse;
import com.iit.internship.dto.response.InternshipStatusHistoryResponse;
import com.iit.internship.service.InternshipService;

import jakarta.validation.Valid;

/**
 * REST entry point for internships.
 *
 * <p>The controller only routes and validates payloads. Identity, role,
 * ownership, data scoping and all business/transition rules are enforced in
 * {@link InternshipService} through {@code CurrentUserProvider} and
 * {@code InternshipAccessPolicy}. No client-supplied status, actor, user id or
 * role is accepted, and only DTOs are returned.
 */
@RestController
@RequestMapping("/api/internships")
public class InternshipController {

    private final InternshipService internshipService;

    public InternshipController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    /** Student creates a DRAFT request for himself; 201 Created. */
    @PostMapping
    public ResponseEntity<InternshipResponse> createInternship(
            @Valid @RequestBody InternshipCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(internshipService.createForCurrentStudent(request));
    }

    /** Role-scoped listing: admin all, student own, teachers/industrial assigned only. */
    @GetMapping
    public ResponseEntity<List<InternshipResponse>> listInternships() {
        return ResponseEntity.ok(internshipService.findAllForCurrentPrincipal());
    }

    @GetMapping("/{internshipId}")
    public ResponseEntity<InternshipResponse> getInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.requireByIdForReader(internshipId));
    }

    /** Existing DRAFT-only edit, restricted to the owning student or an admin. */
    @PutMapping("/{internshipId}")
    public ResponseEntity<InternshipResponse> updateInternship(
            @PathVariable Long internshipId,
            @Valid @RequestBody InternshipUpdateRequest request) {
        return ResponseEntity.ok(
                internshipService.updateDetailsForCurrentPrincipal(internshipId, request));
    }

    /** Owning student submits his own DRAFT internship. */
    @PostMapping("/{internshipId}/submit")
    public ResponseEntity<InternshipResponse> submitInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.submitForCurrentStudent(internshipId));
    }

    /** Administrative rejection back to DRAFT with a mandatory reason. */
    @PostMapping("/{internshipId}/reject")
    public ResponseEntity<InternshipResponse> rejectInternship(
            @PathVariable Long internshipId,
            @Valid @RequestBody InternshipReasonRequest request) {
        return ResponseEntity.ok(internshipService.rejectForCurrentAdmin(internshipId, request));
    }

    @PostMapping("/{internshipId}/validate")
    public ResponseEntity<InternshipResponse> validateInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.validateForCurrentAdmin(internshipId));
    }

    @PostMapping("/{internshipId}/start")
    public ResponseEntity<InternshipResponse> startInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.startForCurrentAdmin(internshipId));
    }

    @PostMapping("/{internshipId}/complete")
    public ResponseEntity<InternshipResponse> completeInternship(@PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.completeForCurrentAdmin(internshipId));
    }

    /** Administrative cancellation with a mandatory reason; history is preserved. */
    @PostMapping("/{internshipId}/cancel")
    public ResponseEntity<InternshipResponse> cancelInternship(
            @PathVariable Long internshipId,
            @Valid @RequestBody InternshipReasonRequest request) {
        return ResponseEntity.ok(internshipService.cancelForCurrentAdmin(internshipId, request));
    }

    /** Append-only status audit trail, within the caller's normal read scope. */
    @GetMapping("/{internshipId}/status-history")
    public ResponseEntity<List<InternshipStatusHistoryResponse>> listStatusHistory(
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(internshipService.listStatusHistoryForReader(internshipId));
    }
}
