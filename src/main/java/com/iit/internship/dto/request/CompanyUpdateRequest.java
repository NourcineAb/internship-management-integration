package com.iit.internship.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Admin input for replacing the editable scalar data of a company. The PUT
 * semantics apply to the company fields and its two embeddables only:
 * internships and industrial supervisors are never part of this payload.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyUpdateRequest {

    @NotBlank
    @Size(max = 200)
    private String name;

    @NotBlank
    @Size(max = 100)
    private String registrationNumber;

    @NotBlank
    @Size(max = 100)
    private String country;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 20)
    private String postalCode;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String contactFirstName;

    @Size(max = 100)
    private String contactLastName;

    @Email
    @Size(max = 255)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;
}
