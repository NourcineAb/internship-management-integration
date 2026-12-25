package com.iit.internship.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.SpecialtyUpsertRequest;
import com.iit.internship.dto.response.SpecialtyResponse;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.exception.DuplicateSpecialtyException;
import com.iit.internship.mapper.SpecialtyMapper;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.security.CurrentUserProvider;

/**
 * Specialty catalog reads and admin management. Entities are mapped to DTOs
 * inside the transaction and never returned to callers.
 */
@Service
@Transactional(readOnly = true)
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;
    private final SpecialtyMapper specialtyMapper;
    private final CurrentUserProvider currentUserProvider;

    public SpecialtyService(
            SpecialtyRepository specialtyRepository,
            SpecialtyMapper specialtyMapper,
            CurrentUserProvider currentUserProvider) {
        this.specialtyRepository = specialtyRepository;
        this.specialtyMapper = specialtyMapper;
        this.currentUserProvider = currentUserProvider;
    }

    /** Active specialties only, already sorted by name by the repository query. */
    public List<SpecialtyResponse> findActiveSpecialties() {
        return specialtyMapper.toResponses(specialtyRepository.findByActiveTrueOrderByNameAsc());
    }

    /**
     * One specialty by id, including its {@code active} state. A missing id is
     * reported as {@link NoSuchElementException}, mapped to 404 by the advice.
     */
    public SpecialtyResponse requireById(Long specialtyId) {
        if (specialtyId == null) {
            throw new IllegalArgumentException("Specialty id is required");
        }
        return specialtyRepository.findById(specialtyId)
                .map(specialtyMapper::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Specialty not found"));
    }

    /** All specialties, including inactive entries, for the pedagogical admin. */
    public List<SpecialtyResponse> findAllForAdmin() {
        requireAdmin();
        return specialtyMapper.toResponses(specialtyRepository.findAllByOrderByNameAsc());
    }

    /** One specialty by id for the pedagogical admin. */
    public SpecialtyResponse requireByIdForAdmin(Long specialtyId) {
        requireAdmin();
        return specialtyMapper.toResponse(requireEntityById(specialtyId));
    }

    /** Creates a specialty with database uniqueness as the final concurrency guard. */
    @Transactional
    public SpecialtyResponse create(SpecialtyUpsertRequest request) {
        requireAdmin();
        assertRequestPresent(request);

        String code = normalizeRequired(request.getCode(), "Specialty code");
        String name = normalizeRequired(request.getName(), "Specialty name");
        assertAvailable(code, name, null);

        Specialty specialty = new Specialty(code, name);
        specialty.setDescription(normalizeOptional(request.getDescription()));
        specialty.setActive(requireActive(request));
        return save(specialty);
    }

    /** Replaces scalar fields and active state; referenced records remain intact. */
    @Transactional
    public SpecialtyResponse update(Long specialtyId, SpecialtyUpsertRequest request) {
        requireAdmin();
        assertRequestPresent(request);
        Specialty specialty = requireEntityById(specialtyId);

        String code = normalizeRequired(request.getCode(), "Specialty code");
        String name = normalizeRequired(request.getName(), "Specialty name");
        assertAvailable(code, name, specialty.getId());

        specialty.setCode(code);
        specialty.setName(name);
        specialty.setDescription(normalizeOptional(request.getDescription()));
        specialty.setActive(requireActive(request));
        return save(specialty);
    }

    private void requireAdmin() {
        currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN);
    }

    private Specialty requireEntityById(Long specialtyId) {
        if (specialtyId == null) {
            throw new IllegalArgumentException("Specialty id is required");
        }
        return specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new NoSuchElementException("Specialty not found"));
    }

    private void assertRequestPresent(SpecialtyUpsertRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Specialty request is required");
        }
    }

    private boolean requireActive(SpecialtyUpsertRequest request) {
        if (request.getActive() == null) {
            throw new IllegalArgumentException("Specialty active state is required");
        }
        return request.getActive();
    }

    private String normalizeRequired(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void assertAvailable(String code, String name, Long currentId) {
        if (specialtyRepository.findByCode(code)
                .filter(existing -> !Objects.equals(existing.getId(), currentId))
                .isPresent()
                || specialtyRepository.findByName(name)
                        .filter(existing -> !Objects.equals(existing.getId(), currentId))
                        .isPresent()) {
            throw new DuplicateSpecialtyException();
        }
    }

    private SpecialtyResponse save(Specialty specialty) {
        try {
            return specialtyMapper.toResponse(specialtyRepository.saveAndFlush(specialty));
        } catch (DataIntegrityViolationException exception) {
            if (isSpecialtyUniqueConstraint(exception)) {
                throw new DuplicateSpecialtyException();
            }
            throw exception;
        }
    }

    private boolean isSpecialtyUniqueConstraint(DataIntegrityViolationException exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return "uk_specialties_code".equals(violation.getConstraintName())
                        || "uk_specialties_name".equals(violation.getConstraintName());
            }
        }
        return false;
    }
}
