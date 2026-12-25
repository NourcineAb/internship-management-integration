package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.SpecialtyResponse;
import com.iit.internship.entity.Specialty;

/**
 * Stateless entity-to-DTO mapping for the specialty catalog. Only scalar fields
 * are copied: the lazy {@code teachers} relation is never accessed.
 */
@Component
public class SpecialtyMapper {

    public SpecialtyResponse toResponse(Specialty specialty) {
        if (specialty == null) {
            return null;
        }
        return new SpecialtyResponse(
                specialty.getId(),
                specialty.getCode(),
                specialty.getName(),
                specialty.getDescription(),
                specialty.isActive());
    }

    public List<SpecialtyResponse> toResponses(List<Specialty> specialties) {
        if (specialties == null || specialties.isEmpty()) {
            return List.of();
        }
        List<SpecialtyResponse> responses = new ArrayList<>(specialties.size());
        for (Specialty specialty : specialties) {
            responses.add(toResponse(specialty));
        }
        return responses;
    }
}
