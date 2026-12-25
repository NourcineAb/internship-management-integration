package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.response.SpecialtyResponse;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.SpecialtyService;

/**
 * REST entry point for the read-only specialty catalog.
 *
 * <p>Every authenticated role may read it. Authentication is checked through
 * {@link CurrentUserProvider}; no user id or role is accepted from the client.
 * Only DTOs are returned, never JPA entities.
 */
@RestController
@RequestMapping("/api/specialties")
public class SpecialtyController {

    private final SpecialtyService specialtyService;
    private final CurrentUserProvider currentUserProvider;

    public SpecialtyController(
            SpecialtyService specialtyService,
            CurrentUserProvider currentUserProvider) {
        this.specialtyService = specialtyService;
        this.currentUserProvider = currentUserProvider;
    }

    /** A. Active specialties only, sorted by name. */
    @GetMapping
    public ResponseEntity<List<SpecialtyResponse>> listActiveSpecialties() {
        currentUserProvider.requirePrincipal();
        return ResponseEntity.ok(specialtyService.findActiveSpecialties());
    }

    /** B. One specialty by id, with its {@code active} state. */
    @GetMapping("/{specialtyId}")
    public ResponseEntity<SpecialtyResponse> getSpecialty(@PathVariable Long specialtyId) {
        currentUserProvider.requirePrincipal();
        return ResponseEntity.ok(specialtyService.requireById(specialtyId));
    }
}
