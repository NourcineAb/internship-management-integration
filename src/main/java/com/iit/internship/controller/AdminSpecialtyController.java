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

import com.iit.internship.dto.request.SpecialtyUpsertRequest;
import com.iit.internship.dto.response.SpecialtyResponse;
import com.iit.internship.service.SpecialtyService;

import jakarta.validation.Valid;

/** Admin-only management API; the public active catalog remains unchanged. */
@RestController
@RequestMapping("/api/admin/specialties")
public class AdminSpecialtyController {

    private final SpecialtyService specialtyService;

    public AdminSpecialtyController(SpecialtyService specialtyService) {
        this.specialtyService = specialtyService;
    }

    @GetMapping
    public ResponseEntity<List<SpecialtyResponse>> listAll() {
        return ResponseEntity.ok(specialtyService.findAllForAdmin());
    }

    @GetMapping("/{specialtyId}")
    public ResponseEntity<SpecialtyResponse> getById(@PathVariable Long specialtyId) {
        return ResponseEntity.ok(specialtyService.requireByIdForAdmin(specialtyId));
    }

    @PostMapping
    public ResponseEntity<SpecialtyResponse> create(@Valid @RequestBody SpecialtyUpsertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(specialtyService.create(request));
    }

    @PutMapping("/{specialtyId}")
    public ResponseEntity<SpecialtyResponse> update(
            @PathVariable Long specialtyId,
            @Valid @RequestBody SpecialtyUpsertRequest request) {
        return ResponseEntity.ok(specialtyService.update(specialtyId, request));
    }
}
