package com.iit.internship.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Read view of a company. The lazy {@code internships} and
 * {@code industrialSupervisors} collections are absent; only scalar company,
 * address and contact fields are exposed.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {

    private Long id;

    private String name;

    private String registrationNumber;

    private String country;

    private String addressLine1;

    private String addressLine2;

    private String postalCode;

    private String city;

    private String contactFirstName;

    private String contactLastName;

    private String contactEmail;

    private String contactPhone;

    private Instant createdAt;

    private Instant updatedAt;
}
