package com.iit.internship.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Grouped global-search results for the authenticated principal.
 *
 * <p>Every list is already scoped to the caller's role by the service: the
 * frontend only maps the ids to role-aware routes and never re-queries.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSearchResponse {

    private String query;

    private List<GlobalSearchInternshipHit> internships;

    private List<GlobalSearchStudentHit> students;

    private List<GlobalSearchCompanyHit> companies;
}
