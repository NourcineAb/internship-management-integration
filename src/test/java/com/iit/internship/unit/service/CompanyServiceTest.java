package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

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
import com.iit.internship.service.CompanyService;

/**
 * Unit tests for CompanyService focusing on company catalog workflow:
 * - Read access for all authenticated roles
 * - Create/update restricted to PEDAGOGICAL_ADMIN
 * - Registration number uniqueness validation
 * - Address/contact embedding
 */
class CompanyServiceTest {

    private CompanyRepository companyRepository;
    private CompanyMapper companyMapper;
    private CurrentUserProvider currentUserProvider;
    private CompanyService service;

    private Company company;

    @BeforeEach
    void setUp() {
        companyRepository = mock(CompanyRepository.class);
        companyMapper = new CompanyMapper();
        currentUserProvider = mock(CurrentUserProvider.class);
        service = new CompanyService(companyRepository, companyMapper, currentUserProvider);

        company = new Company("Test Company", "REG-123", "FR");
        company.setId(1L);
        Address address = new Address();
        address.setLine1("123 Main St");
        address.setCity("Paris");
        company.setAddress(address);
        ContactPerson contact = new ContactPerson();
        contact.setFirstName("John");
        contact.setLastName("Doe");
        contact.setEmail("john@test.com");
        contact.setPhone("123-456-7890");
        company.setContact(contact);

        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    // ------------------------------------------------------------------
    // Read access (all authenticated roles)
    // ------------------------------------------------------------------

    @Test
    void findAll_returnsAllCompaniesOrderedByName() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        when(companyRepository.findAllByOrderByNameAsc()).thenReturn(List.of(company));

        List<CompanyResponse> responses = service.findAll();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getName()).isEqualTo("Test Company");
        assertThat(responses.get(0).getRegistrationNumber()).isEqualTo("REG-123");
        verify(companyRepository).findAllByOrderByNameAsc();
    }

    @Test
    void requireById_returnsCompanyWhenFound() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.SUPERVISOR_TEACHER));
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));

        CompanyResponse response = service.requireById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Test Company");
        verify(companyRepository).findById(1L);
    }

    @Test
    void requireById_throwsWhenNotFound() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.INDUSTRIAL_SUPERVISOR));
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requireById(99L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Company not found: 99");

        verify(companyRepository).findById(99L);
    }

    @Test
    void requireById_throwsWhenIdNull() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.requireById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Company id is required");
    }

    // ------------------------------------------------------------------
    // Create (PEDAGOGICAL_ADMIN only)
    // ------------------------------------------------------------------

    @Test
    void create_createsCompanyWithAddressAndContact() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.existsByRegistrationNumber("REG-456")).thenReturn(false);

        CompanyCreateRequest request = new CompanyCreateRequest(
                "New Company", "REG-456", "DE",
                "Line 1", "Line 2", "75001", "Paris",
                "Jane", "Smith", "jane@test.com", "098-765-4321");

        CompanyResponse response = service.create(request);

        assertThat(response.getName()).isEqualTo("New Company");
        assertThat(response.getRegistrationNumber()).isEqualTo("REG-456");
        assertThat(response.getCountry()).isEqualTo("DE");
        assertThat(response.getAddressLine1()).isEqualTo("Line 1");
        assertThat(response.getCity()).isEqualTo("Paris");
        assertThat(response.getContactFirstName()).isEqualTo("Jane");
        assertThat(response.getContactEmail()).isEqualTo("jane@test.com");

        verify(companyRepository).existsByRegistrationNumber("REG-456");
        verify(companyRepository).save(any(Company.class));
    }

    @Test
    void create_rejectsDuplicateRegistrationNumber() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.existsByRegistrationNumber("REG-123")).thenReturn(true);

        CompanyCreateRequest request = new CompanyCreateRequest(
                "Duplicate", "REG-123", "FR",
                "Addr 1", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("A company with this registration number already exists");

        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    void create_deniesNonAdmin() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN))
                .thenThrow(new AccessDeniedException("Access denied"));

        CompanyCreateRequest request = new CompanyCreateRequest(
                "Test", "REG-999", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AccessDeniedException.class);

        verify(companyRepository, never()).existsByRegistrationNumber(any());
        verify(companyRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Update (PEDAGOGICAL_ADMIN only)
    // ------------------------------------------------------------------

    @Test
    void update_updatesAllFieldsIncludingAddressAndContact() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.existsByRegistrationNumberAndIdNot("REG-789", 1L)).thenReturn(false);

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Updated Name", "REG-789", "US",
                "New Line 1", "New Line 2", "90210", "Beverly Hills",
                "New First", "New Last", "new@test.com", "555-123-4567");

        CompanyResponse response = service.update(1L, request);

        assertThat(response.getName()).isEqualTo("Updated Name");
        assertThat(response.getRegistrationNumber()).isEqualTo("REG-789");
        assertThat(response.getCountry()).isEqualTo("US");
        assertThat(response.getAddressLine1()).isEqualTo("New Line 1");
        assertThat(response.getCity()).isEqualTo("Beverly Hills");
        assertThat(response.getContactFirstName()).isEqualTo("New First");
        assertThat(response.getContactEmail()).isEqualTo("new@test.com");

        verify(companyRepository).existsByRegistrationNumberAndIdNot("REG-789", 1L);
        verify(companyRepository).save(any(Company.class));
    }

    @Test
    void update_rejectsDuplicateRegistrationNumber() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.existsByRegistrationNumberAndIdNot("REG-123", 1L)).thenReturn(true);

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Updated", "REG-123", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("A company with this registration number already exists");

        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    void update_allowsSameRegistrationNumberWhenUnchanged() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.existsByRegistrationNumberAndIdNot("REG-123", 1L)).thenReturn(false);

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Same Reg", "REG-123", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        CompanyResponse response = service.update(1L, request);

        assertThat(response.getRegistrationNumber()).isEqualTo("REG-123");
        verify(companyRepository).save(any(Company.class));
    }

    @Test
    void update_deniesNonAdmin() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN))
                .thenThrow(new AccessDeniedException("Access denied"));
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Hacked", "REG-999", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(AccessDeniedException.class);

        verify(companyRepository, never()).existsByRegistrationNumberAndIdNot(any(), any());
        verify(companyRepository, never()).save(any());
    }

    @Test
    void update_throwsWhenCompanyNotFound() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Name", "REG-999", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Company not found: 99");

        verify(companyRepository, never()).existsByRegistrationNumberAndIdNot(any(), any());
        verify(companyRepository, never()).save(any());
    }

    @Test
    void update_throwsWhenIdNull() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Name", "REG-999", "FR",
                "Addr", null, "12345", "City",
                "First", "Last", "email@test.com", "123");

        assertThatThrownBy(() -> service.update(null, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Company id is required");
    }

    // ------------------------------------------------------------------
    // Address/Contact embedded updates (null safety)
    // ------------------------------------------------------------------

    @Test
    void create_handlesNullAddressAndContactFields() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.existsByRegistrationNumber("REG-NULL")).thenReturn(false);

        CompanyCreateRequest request = new CompanyCreateRequest(
                "Null Fields", "REG-NULL", "FR",
                null, null, null, null,
                null, null, null, null);

        CompanyResponse response = service.create(request);

        assertThat(response.getName()).isEqualTo("Null Fields");
        assertThat(response.getAddressLine1()).isNull();
        assertThat(response.getCity()).isNull();
        assertThat(response.getContactFirstName()).isNull();
        assertThat(response.getContactEmail()).isNull();
    }

    @Test
    void update_handlesNullAddressAndContactFields() {
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN)).thenReturn(Role.PEDAGOGICAL_ADMIN);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.existsByRegistrationNumberAndIdNot("REG-NULL", 1L)).thenReturn(false);

        CompanyUpdateRequest request = new CompanyUpdateRequest(
                "Null Fields", "REG-NULL", "FR",
                null, null, null, null,
                null, null, null, null);

        CompanyResponse response = service.update(1L, request);

        assertThat(response.getAddressLine1()).isNull();
        assertThat(response.getCity()).isNull();
        assertThat(response.getContactFirstName()).isNull();
        assertThat(response.getContactEmail()).isNull();
    }

    // ------------------------------------------------------------------
    // Access control: all operations check authentication
    // ------------------------------------------------------------------

    @Test
    void allOperations_rejectAnonymous() {
        when(currentUserProvider.requirePrincipal()).thenThrow(new AccessDeniedException("Access denied"));
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThatThrownBy(() -> service.findAll())
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.requireById(1L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.create(new CompanyCreateRequest(
                "Test", "REG-1", "FR", null, null, null, null, null, null, null, null)))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.update(1L, new CompanyUpdateRequest(
                "Test", "REG-1", "FR", null, null, null, null, null, null, null, null)))
                .isInstanceOf(AccessDeniedException.class);

        verify(companyRepository, never()).findAllByOrderByNameAsc();
        verify(companyRepository, never()).findById(any());
        verify(companyRepository, never()).existsByRegistrationNumber(any());
        verify(companyRepository, never()).save(any());
    }
}