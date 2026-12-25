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
 * Input for updating a follow-up meeting managed by the supervisor teacher.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeetingUpdateRequest {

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
