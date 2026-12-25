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

import com.iit.internship.dto.request.ObservationCreateRequest;
import com.iit.internship.dto.response.ObservationResponse;
import com.iit.internship.service.ObservationService;

import jakarta.validation.Valid;

/**
 * REST entry point for observations attached to an internship.
 *
 * <p>The controller only routes and validates. Identity, role, internship
 * assignment and read scope are enforced in {@link ObservationService} via
 * {@code CurrentUserProvider} and {@code InternshipAccessPolicy}. Only DTOs
 * are returned and no client-supplied author or role is accepted.
 */
@RestController
@RequestMapping("/api/internships/{internshipId}/industrial-observations")
public class IndustrialObservationController {

    private final ObservationService observationService;

    public IndustrialObservationController(ObservationService observationService) {
        this.observationService = observationService;
    }

    /** Readable within the caller's normal internship read scope. */
    @GetMapping
    public ResponseEntity<List<ObservationResponse>> listObservations(
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(observationService.findAllForReader(internshipId));
    }

    /** Only the assigned industrial supervisor may add an observation; 201 Created. */
    @PostMapping
    public ResponseEntity<ObservationResponse> createObservation(
            @PathVariable Long internshipId,
            @Valid @RequestBody ObservationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(observationService.createForCurrentIndustrialSupervisor(internshipId, request));
    }
}
