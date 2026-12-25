package com.iit.internship.dto.request;

import java.time.LocalDateTime;

import com.iit.internship.entity.MeetingMode;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Input for creating a follow-up meeting for an internship.
 * Organizer is the authenticated supervisor teacher; internship is from the path.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeetingCreateRequest {

    @NotNull
    private LocalDateTime scheduledAt;

    @NotNull
    @Min(1)
    private Integer durationMinutes;

    @NotNull
    private MeetingMode mode;

    @Size(max = 500)
    private String locationOrLink;

    private String agenda;
}
