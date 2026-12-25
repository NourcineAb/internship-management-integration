package com.iit.internship.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One company result: scalar address and contact fields only. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSearchCompanyHit {

    private Long id;

    private String name;

    private String city;

    private String country;

    private String contactName;
}
