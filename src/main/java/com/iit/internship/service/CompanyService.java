package com.iit.internship.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.CompanyCreateRequest;
import com.iit.internship.dto.request.CompanyUpdateRequest;
import com.iit.internship.dto.response.CompanyResponse;
import com.iit.internship.entity.Address;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.ContactPerson;
import com.iit.internship.entity.Role;
import com.iit.internship.mapper.CompanyMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.security.CurrentUserProvider;

/**
 * Company catalog workflow. Reads require an authenticated principal; writes
 * require {@link Role#PEDAGOGICAL_ADMIN}, with the role always taken from
 * {@link CurrentUserProvider}. Entities are mapped to DTOs inside the service
 * transaction and never returned to callers.
 *
 * <p>Update touches only scalar company fields and the two embeddables.
 * Internship and industrial-supervisor relations are deliberately untouched,
 * and no delete operation is exposed.
 */
@Service
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final CurrentUserProvider currentUserProvider;

    public CompanyService(
            CompanyRepository companyRepository,
            CompanyMapper companyMapper,
            CurrentUserProvider currentUserProvider) {
        this.companyRepository = companyRepository;
        this.companyMapper = companyMapper;
        this.currentUserProvider = currentUserProvider;
    }

    /** Catalog for every authenticated role, ordered by name. */
    public List<CompanyResponse> findAll() {
        currentUserProvider.requirePrincipal();
        return companyMapper.toResponses(companyRepository.findAllByOrderByNameAsc());
    }

    /** One company for every authenticated role; a missing id maps to 404. */
    public CompanyResponse requireById(Long companyId) {
        currentUserProvider.requirePrincipal();
        return companyMapper.toResponse(requireEntityById(companyId));
    }

    /** Creation reserved to the pedagogical admin. */
    @Transactional
    public CompanyResponse create(CompanyCreateRequest request) {
        currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN);
        assertRegistrationNumberAvailable(request.getRegistrationNumber(), null);

        Company company = new Company(
                request.getName(),
                request.getRegistrationNumber(),
                request.getCountry());
        applyAddress(
                company,
                request.getAddressLine1(),
                request.getAddressLine2(),
                request.getPostalCode(),
                request.getCity());
        applyContact(
                company,
                request.getContactFirstName(),
                request.getContactLastName(),
                request.getContactEmail(),
                request.getContactPhone());
        return companyMapper.toResponse(companyRepository.save(company));
    }

    /** Full scalar/embeddable update reserved to the pedagogical admin. */
    @Transactional
    public CompanyResponse update(Long companyId, CompanyUpdateRequest request) {
        currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN);
        Company company = requireEntityById(companyId);
        assertRegistrationNumberAvailable(request.getRegistrationNumber(), company.getId());

        company.setName(request.getName());
        company.setRegistrationNumber(request.getRegistrationNumber());
        company.setCountry(request.getCountry());
        applyAddress(
                company,
                request.getAddressLine1(),
                request.getAddressLine2(),
                request.getPostalCode(),
                request.getCity());
        applyContact(
                company,
                request.getContactFirstName(),
                request.getContactLastName(),
                request.getContactEmail(),
                request.getContactPhone());
        return companyMapper.toResponse(companyRepository.save(company));
    }

    private Company requireEntityById(Long companyId) {
        if (companyId == null) {
            throw new IllegalArgumentException("Company id is required");
        }
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new NoSuchElementException("Company not found: " + companyId));
    }

    /**
     * The entity already declares a unique constraint on registration number.
     * The pre-check gives a deterministic 409 instead of relying on a database
     * integrity error; the database constraint remains the final guard.
     */
    private void assertRegistrationNumberAvailable(String registrationNumber, Long currentCompanyId) {
        boolean exists = currentCompanyId == null
                ? companyRepository.existsByRegistrationNumber(registrationNumber)
                : companyRepository.existsByRegistrationNumberAndIdNot(
                        registrationNumber, currentCompanyId);
        if (exists) {
            throw new IllegalStateException("A company with this registration number already exists");
        }
    }

    private void applyAddress(
            Company company, String line1, String line2, String postalCode, String city) {
        Address address = company.getAddress();
        if (address == null) {
            address = new Address();
            company.setAddress(address);
        }
        address.setLine1(line1);
        address.setLine2(line2);
        address.setPostalCode(postalCode);
        address.setCity(city);
    }

    private void applyContact(
            Company company, String firstName, String lastName, String email, String phone) {
        ContactPerson contact = company.getContact();
        if (contact == null) {
            contact = new ContactPerson();
            company.setContact(contact);
        }
        contact.setFirstName(firstName);
        contact.setLastName(lastName);
        contact.setEmail(email);
        contact.setPhone(phone);
    }
}
