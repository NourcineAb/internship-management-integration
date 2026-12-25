package com.iit.internship.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.response.GlobalSearchResponse;
import com.iit.internship.service.GlobalSearchService;

/**
 * Global topbar search endpoint.
 *
 * <p>The route only requires authentication: scoping (which internships,
 * students and companies the caller may see) and matching are enforced in
 * {@link GlobalSearchService}, so results never cross role boundaries.
 */
@RestController
@RequestMapping("/api/search")
public class GlobalSearchController {

    private final GlobalSearchService searchService;

    public GlobalSearchController(GlobalSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ResponseEntity<GlobalSearchResponse> search(
            @RequestParam(value = "q", required = false) String q) {
        return ResponseEntity.ok(searchService.search(q));
    }
}
