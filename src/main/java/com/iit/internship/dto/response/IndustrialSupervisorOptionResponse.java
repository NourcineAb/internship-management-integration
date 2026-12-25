package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Selectable industrial supervisor belonging to a company. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class IndustrialSupervisorOptionResponse {

    private Long id;
    private String name;
    private String email;
    private String position;
    private Long companyId;
}
