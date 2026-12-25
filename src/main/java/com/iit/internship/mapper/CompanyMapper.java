package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.CompanyResponse;
import com.iit.internship.entity.Address;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.ContactPerson;

/**
 * Stateless entity-to-DTO mapping for companies. Only scalar fields are copied,
 * including the two embeddables; the lazy internship and supervisor collections
 * are never accessed.
 */
@Component
public class CompanyMapper {

    public CompanyResponse toResponse(Company company) {
        if (company == null) {
            return null;
        }
        Address address = company.getAddress();
        ContactPerson contact = company.getContact();
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getRegistrationNumber(),
                company.getCountry(),
                address == null ? null : address.getLine1(),
                address == null ? null : address.getLine2(),
                address == null ? null : address.getPostalCode(),
                address == null ? null : address.getCity(),
                contact == null ? null : contact.getFirstName(),
                contact == null ? null : contact.getLastName(),
                contact == null ? null : contact.getEmail(),
                contact == null ? null : contact.getPhone(),
                company.getCreatedAt(),
                company.getUpdatedAt());
    }

    public List<CompanyResponse> toResponses(List<Company> companies) {
        if (companies == null || companies.isEmpty()) {
            return List.of();
        }
        List<CompanyResponse> responses = new ArrayList<>(companies.size());
        for (Company company : companies) {
            responses.add(toResponse(company));
        }
        return responses;
    }
}
