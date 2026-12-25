package com.iit.internship.dto.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Simple internship statistics for administrative dashboards.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InternshipStatsResponse {

    private long total;
    private Map<String, Long> byStatus;
    private Map<String, Long> byType;
}
