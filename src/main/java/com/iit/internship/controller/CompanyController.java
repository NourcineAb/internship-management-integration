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

import com.iit.internship.dto.request.CompanyCreateRequest;
import com.iit.internship.dto.request.CompanyUpdateRequest;
import com.iit.internship.dto.response.CompanyResponse;
import com.iit.internship.service.CompanyService;

import jakarta.validation.Valid;

/**
 * REST entry point for the company catalog.
 *
 * <p>Reads are available to every authenticated user and writes are restricted
 * to {@code PEDAGOGICAL_ADMIN}. Those checks live in {@link CompanyService} and
 * use {@code CurrentUserProvider}; the controller only routes and validates
 * payloads. Only DTOs are returned, never JPA entities.
 */
@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    /** A. Catalog for every authenticated role, ordered by name. */
    @GetMapping
    public ResponseEntity<List<CompanyResponse>> listCompanies() {
        return ResponseEntity.ok(companyService.findAll());
    }

    /** B. One company for every authenticated role. */
    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> getCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(companyService.requireById(companyId));
    }

    /** C. Pedagogical admin creation; 201 Created. */
    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(
            @Valid @RequestBody CompanyCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.create(request));
    }

    /** D. Pedagogical admin full update; 200 OK. */
    @PutMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable Long companyId,
            @Valid @RequestBody CompanyUpdateRequest request) {
        return ResponseEntity.ok(companyService.update(companyId, request));
    }
}
