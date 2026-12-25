package com.iit.internship.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.ObservationCreateRequest;
import com.iit.internship.dto.response.ObservationResponse;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.ObservationMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.validator.InternshipAccessPolicy;

@Service
@Transactional(readOnly = true)
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final InternshipAccessPolicy accessPolicy;
    private final ObservationMapper observationMapper;

    public ObservationService(
            ObservationRepository observationRepository,
            InternshipRepository internshipRepository,
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider,
            InternshipAccessPolicy accessPolicy,
            ObservationMapper observationMapper) {
        this.observationRepository = observationRepository;
        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
        this.accessPolicy = accessPolicy;
        this.observationMapper = observationMapper;
    }

    /** Readable by every role allowed to see the internship itself (per InternshipAccessPolicy). */
    public List<ObservationResponse> findAllForReader(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireInternship(internshipId);
        accessPolicy.assertCanRead(principal, internship);
        return observationMapper.toResponses(
                observationRepository.findByInternshipIdOrderByCreatedAtDesc(internshipId));
    }

    /**
     * Observations written by the supervisor teacher assigned to this
     * internship. Only that teacher or the owning student may read them.
     */
    public List<ObservationResponse> findAllForSupervisorReader(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireInternship(internshipId);
        accessPolicy.assertCanReadSupervisorObservations(principal, internship);

        Long supervisorUserId = internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null
                ? null
                : internship.getSupervision().getTeacher().getId();
        if (supervisorUserId == null) {
            return List.of();
        }
        return observationMapper.toResponses(
                observationRepository.findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(
                        internshipId, supervisorUserId));
    }

    /** Creation restricted to the assigned INDUSTRIAL_SUPERVISOR, for himself. */
    @Transactional
    public ObservationResponse createForCurrentIndustrialSupervisor(
            Long internshipId, ObservationCreateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireInternship(internshipId);
        accessPolicy.assertIndustrialAssignee(principal, internship);

        User author = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Actor user not found: " + principal.getUserId()));

        Observation observation =
                new Observation(internship, author, request.getType(), request.getContent());
        return observationMapper.toResponse(observationRepository.saveAndFlush(observation));
    }

    /** Creation by the assigned supervisor teacher (encadrant) for internships they supervise. */
    @Transactional
    public ObservationResponse createForCurrentSupervisorTeacher(
            Long internshipId, ObservationCreateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        if (principal.getRole() != Role.SUPERVISOR_TEACHER) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only a supervisor teacher can add teacher observations/recommendations");
        }
        Internship internship = requireInternship(internshipId);
        if (internship == null
                || internship.getSupervision() == null
                || internship.getSupervision().getTeacher() == null
                || internship.getSupervision().getTeacher().getId() == null
                || !internship.getSupervision().getTeacher().getId().equals(principal.getUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "A supervisor teacher may only add observations/recommendations to assigned internships");
        }

        User author = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Actor user not found: " + principal.getUserId()));

        Observation observation =
                new Observation(internship, author, request.getType(), request.getContent());
        return observationMapper.toResponse(observationRepository.saveAndFlush(observation));
    }

    private Internship requireInternship(Long internshipId) {
        if (internshipId == null) {
            throw new IllegalArgumentException("Internship id is required");
        }
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + internshipId));
    }
}
