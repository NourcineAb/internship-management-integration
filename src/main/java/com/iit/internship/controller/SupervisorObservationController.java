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
 * REST entry point for supervisor (teacher) observations/recommendations on an internship.
 */
@RestController
@RequestMapping("/api/internships/{internshipId}/supervisor-observations")
public class SupervisorObservationController {

    private final ObservationService observationService;

    public SupervisorObservationController(ObservationService observationService) {
        this.observationService = observationService;
    }

    /** Read observations written by the assigned supervisor teacher; owner student or that teacher only. */
    @GetMapping
    public ResponseEntity<List<ObservationResponse>> listSupervisorObservations(
            @PathVariable Long internshipId) {
        return ResponseEntity.ok(observationService.findAllForSupervisorReader(internshipId));
    }

    /**
     * Only the assigned supervisor teacher (encadrant) may add an observation or recommendation; 201 Created.
     * ObservationType is provided by the client (OBSERVATION or RECOMMENDATION, etc., per existing enum).
     */
    @PostMapping
    public ResponseEntity<ObservationResponse> createSupervisorObservation(
            @PathVariable Long internshipId,
            @Valid @RequestBody ObservationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(observationService.createForCurrentSupervisorTeacher(internshipId, request));
    }
}
