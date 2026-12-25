package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.ObservationResponse;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.User;

/**
 * Stateless entity-to-DTO mapping for observations. Only scalar fields are
 * copied; all calls occur inside a transactional service method so the LAZY
 * author and meeting relations are initialized there.
 */
@Component
public class ObservationMapper {

    public ObservationResponse toResponse(Observation observation) {
        if (observation == null) {
            return null;
        }
        User author = observation.getAuthor();
        return new ObservationResponse(
                observation.getId(),
                observation.getInternship() == null ? null : observation.getInternship().getId(),
                observation.getMeeting() == null ? null : observation.getMeeting().getId(),
                author == null ? null : author.getId(),
                author == null ? null : author.getFirstName(),
                author == null ? null : author.getLastName(),
                observation.getType(),
                observation.getContent(),
                observation.getCreatedAt());
    }

    public List<ObservationResponse> toResponses(List<Observation> observations) {
        if (observations == null || observations.isEmpty()) {
            return List.of();
        }
        List<ObservationResponse> responses = new ArrayList<>(observations.size());
        for (Observation observation : observations) {
            responses.add(toResponse(observation));
        }
        return responses;
    }
}
