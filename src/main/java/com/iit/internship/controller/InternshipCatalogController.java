package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.response.IndustrialSupervisorOptionResponse;
import com.iit.internship.dto.response.SupervisionAssignmentOptionResponse;
import com.iit.internship.service.InternshipService;

/**
 * Read-only catalog endpoints used by the student internship creation form.
 * Access rules live in SecurityConfig and the service layer.
 */
@RestController
public class InternshipCatalogController {

    private final InternshipService internshipService;

    public InternshipCatalogController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    /** Academic supervision assignments belonging to the authenticated student. */
    @GetMapping("/api/student/supervision-assignments")
    public ResponseEntity<List<SupervisionAssignmentOptionResponse>> listOwnSupervisionAssignments() {
        return ResponseEntity.ok(internshipService.listCurrentStudentSupervisionOptions());
    }

    /** Industrial supervisors attached to one company. */
    @GetMapping("/api/companies/{companyId}/industrial-supervisors")
    public ResponseEntity<List<IndustrialSupervisorOptionResponse>> listCompanyIndustrialSupervisors(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(internshipService.listIndustrialSupervisorsForCompany(companyId));
    }
}
