package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Catalog view of an academic specialty. The lazy {@code teachers} relation is
 * deliberately absent.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SpecialtyResponse {

    private Long id;

    private String code;

    private String name;

    private String description;

    private boolean active;
}
