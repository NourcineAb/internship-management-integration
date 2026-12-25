package com.iit.internship.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.iit.internship.dto.request.ProgressRejectionRequest;
import com.iit.internship.dto.request.ProgressSubmissionCreateRequest;
import com.iit.internship.dto.request.ProgressValidationRequest;
import com.iit.internship.dto.response.ProgressSubmissionResponse;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.ProgressManagementService;

import jakarta.validation.Valid;

/**
 * REST entry point for Progress Management.
 *
 * <p>The controller only routes to the role-specific methods of
 * {@link ProgressManagementService}: every ownership / assignee check remains
 * in the service policy and no business relation is re-checked here. The sole
 * exception is the dispatch itself: a role with no matching secured operation
 * ({@code PEDAGOGICAL_ADMIN}) is refused before any service call.
 *
 * <p>The response type varies by role on purpose: students and academic
 * supervisors receive {@code ProgressSubmissionResponse}, industrial
 * supervisors receive the restricted {@code ProgressSubmissionIndustrialResponse}.
 * {@code Object} is therefore used as the HTTP body type; the runtime DTO is
 * always one of those two types, never a JPA entity.
 */
@RestController
@RequestMapping("/api")
public class ProgressManagementController {

    private static final String ROLE_NOT_ALLOWED = "Progress Management is not available for this role";

    private final ProgressManagementService progressService;
    private final CurrentUserProvider currentUserProvider;

    public ProgressManagementController(
            ProgressManagementService progressService,
            CurrentUserProvider currentUserProvider) {
        this.progressService = progressService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * A. New attempt, student only. Client DTOs are forwarded unchanged: their
     * conversion into entities, the internship association and the saves all
     * happen inside the transaction of
     * {@link ProgressManagementService#submitForStudent}.
     */
    @PostMapping("/internships/{internshipId}/progress-submissions")
    public ResponseEntity<ProgressSubmissionResponse> submit(
            @PathVariable Long internshipId,
            @Valid @RequestBody ProgressSubmissionCreateRequest request) {
        ProgressSubmissionResponse response = progressService.submitForStudent(
                internshipId,
                request.getStage(),
                request.getSummary(),
                request.getProgressPercentage(),
                request.getReportedAt(),
                request.getDeliverables());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * B. Attempts of one internship. {@code stage} is optional: without it all
     * stages are returned. The projection is chosen from the authenticated
     * role, never from a client parameter.
     */
    @GetMapping("/internships/{internshipId}/progress-submissions")
    public ResponseEntity<Object> listByInternship(
            @PathVariable Long internshipId,
            @RequestParam(required = false) ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();

        Object body;
        if (stage == null) {
            body = switch (principal.getRole()) {
                case STUDENT -> progressService.listByInternshipIdForStudent(internshipId);
                case SUPERVISOR_TEACHER -> progressService.listByInternshipIdForTeacher(internshipId);
                case INDUSTRIAL_SUPERVISOR -> progressService.listByInternshipIdForIndustrial(internshipId);
                case PEDAGOGICAL_ADMIN -> throw forbidden();
            };
        } else {
            body = switch (principal.getRole()) {
                case STUDENT -> progressService.listByInternshipIdAndStageForStudent(internshipId, stage);
                case SUPERVISOR_TEACHER -> progressService.listByInternshipIdAndStageForTeacher(internshipId, stage);
                case INDUSTRIAL_SUPERVISOR ->
                        progressService.listByInternshipIdAndStageForIndustrial(internshipId, stage);
                case PEDAGOGICAL_ADMIN -> throw forbidden();
            };
        }
        return ResponseEntity.ok(body);
    }

    /**
     * C. Latest attempt of a stage. Adopted strategy: 404 NOT_FOUND when no
     * attempt exists. "Latest" is a resource-oriented sub-resource, so its
     * absence is a missing resource; 204 would ambiguously suggest a successful
     * operation without a body on a GET.
     */
    @GetMapping("/internships/{internshipId}/progress-submissions/latest")
    public ResponseEntity<Object> latestByInternship(
            @PathVariable Long internshipId,
            @RequestParam ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();

        Object body = switch (principal.getRole()) {
            case STUDENT -> progressService.latestByInternshipIdAndStageForStudent(internshipId, stage)
                    .orElseThrow(() -> latestNotFound(stage));
            case SUPERVISOR_TEACHER -> progressService.latestByInternshipIdAndStageForTeacher(internshipId, stage)
                    .orElseThrow(() -> latestNotFound(stage));
            case INDUSTRIAL_SUPERVISOR ->
                    progressService.latestByInternshipIdAndStageForIndustrial(internshipId, stage)
                            .orElseThrow(() -> latestNotFound(stage));
            case PEDAGOGICAL_ADMIN -> throw forbidden();
        };
        return ResponseEntity.ok(body);
    }

    /** D. One attempt by id, projected according to the authenticated role. */
    @GetMapping("/progress-submissions/{submissionId}")
    public ResponseEntity<Object> getSubmission(@PathVariable Long submissionId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();

        Object body = switch (principal.getRole()) {
            case STUDENT -> progressService.requireByIdForStudent(submissionId);
            case SUPERVISOR_TEACHER -> progressService.requireByIdForTeacher(submissionId);
            case INDUSTRIAL_SUPERVISOR -> progressService.requireByIdForIndustrial(submissionId);
            case PEDAGOGICAL_ADMIN -> throw forbidden();
        };
        return ResponseEntity.ok(body);
    }

    /** E. Academic validation; the exact teacher role is enforced by the service. */
    @PostMapping("/progress-submissions/{submissionId}/validate")
    public ResponseEntity<ProgressSubmissionResponse> validate(
            @PathVariable Long submissionId,
            @Valid @RequestBody ProgressValidationRequest request) {
        return ResponseEntity.ok(
                progressService.validateForTeacher(submissionId, request.getValidatorComment()));
    }

    /** F. Academic rejection; the exact teacher role is enforced by the service. */
    @PostMapping("/progress-submissions/{submissionId}/reject")
    public ResponseEntity<ProgressSubmissionResponse> reject(
            @PathVariable Long submissionId,
            @Valid @RequestBody ProgressRejectionRequest request) {
        return ResponseEntity.ok(progressService.rejectForTeacher(
                submissionId,
                request.getRejectionReason(),
                request.getValidatorComment()));
    }

    /**
     * G. No deliverable endpoint: {@code ProgressSubmissionResponse} and
     * {@code ProgressSubmissionIndustrialResponse} already carry the
     * deliverable DTOs produced from the same service transaction.
     */

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, ROLE_NOT_ALLOWED);
    }

    private ResponseStatusException latestNotFound(ProgressStage stage) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No progress submission exists for stage " + stage);
    }
}
