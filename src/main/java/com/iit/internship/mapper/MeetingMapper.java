package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.MeetingResponse;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;

/**
 * Stateless entity-to-DTO mapping for meetings.
 */
@Component
public class MeetingMapper {

    public MeetingResponse toResponse(Meeting meeting) {
        if (meeting == null) {
            return null;
        }
        Teacher organizer = meeting.getOrganizer();
        User organizerUser = organizer == null ? null : organizer.getUser();
        return new MeetingResponse(
                meeting.getId(),
                meeting.getInternship() == null ? null : meeting.getInternship().getId(),
                organizer == null ? null : organizer.getId(),
                organizerUser == null ? null : organizerUser.getFirstName(),
                organizerUser == null ? null : organizerUser.getLastName(),
                organizerUser == null ? null : organizerUser.getEmail(),
                meeting.getScheduledAt(),
                meeting.getDurationMinutes(),
                meeting.getMode(),
                meeting.getLocationOrLink(),
                meeting.getAgenda(),
                meeting.getStatus(),
                meeting.getCreatedAt(),
                meeting.getUpdatedAt());
    }

    public List<MeetingResponse> toResponses(List<Meeting> meetings) {
        if (meetings == null || meetings.isEmpty()) {
            return List.of();
        }
        List<MeetingResponse> responses = new ArrayList<>(meetings.size());
        for (Meeting meeting : meetings) {
            responses.add(toResponse(meeting));
        }
        return responses;
    }
}
