package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.specialty;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.iit.internship.dto.request.SpecialtyUpsertRequest;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.exception.DuplicateSpecialtyException;
import com.iit.internship.mapper.SpecialtyMapper;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.SpecialtyService;

class SpecialtyServiceTest {

    private SpecialtyRepository repository;
    private SpecialtyService service;

    @BeforeEach
    void setUp() {
        repository = mock(SpecialtyRepository.class);
        service = new SpecialtyService(repository, new SpecialtyMapper(), new CurrentUserProvider());
        authenticate(Role.PEDAGOGICAL_ADMIN);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void adminCanListAllSpecialtiesIncludingInactiveOnes() {
        Specialty active = specialty(1, "INFO");
        Specialty inactive = specialty(2, "GL");
        inactive.setActive(false);
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(active, inactive));

        var result = service.findAllForAdmin();

        assertThat(result).extracting("id").containsExactly(1L, 2L);
        assertThat(result).extracting("active").containsExactly(true, false);
        verify(repository).findAllByOrderByNameAsc();
    }

    @Test
    void createNormalizesFieldsAndReturnsOnlyResponseData() {
        when(repository.findByCode("INFO")).thenReturn(Optional.empty());
        when(repository.findByName("Informatique")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Specialty.class))).thenAnswer(invocation -> {
            Specialty saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        var response = service.create(request(" INFO ", " Informatique ", "  Réseaux  ", true));

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getCode()).isEqualTo("INFO");
        assertThat(response.getName()).isEqualTo("Informatique");
        assertThat(response.getDescription()).isEqualTo("Réseaux");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void createRejectsDuplicateCodeAndDuplicateName() {
        Specialty duplicateCode = specialty(8, "INFO");
        when(repository.findByCode("INFO")).thenReturn(Optional.of(duplicateCode));

        assertThatThrownBy(() -> service.create(request("INFO", "New Name", null, true)))
                .isInstanceOf(DuplicateSpecialtyException.class);

        when(repository.findByCode("NEW")).thenReturn(Optional.empty());
        when(repository.findByName("Informatique")).thenReturn(Optional.of(specialty(9, "OTHER")));

        assertThatThrownBy(() -> service.create(request("NEW", "Informatique", null, true)))
                .isInstanceOf(DuplicateSpecialtyException.class);
        verify(repository, never()).saveAndFlush(any(Specialty.class));
    }

    @Test
    void updateCanEditAndDeactivateWithoutChangingItsIdentity() {
        Specialty existing = specialty(12, "OLD");
        when(repository.findById(12L)).thenReturn(Optional.of(existing));
        when(repository.findByCode("INFO")).thenReturn(Optional.empty());
        when(repository.findByName("Informatique")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(existing)).thenReturn(existing);

        var response = service.update(12L, request("INFO", "Informatique", null, false));

        assertThat(response.getId()).isEqualTo(12L);
        assertThat(response.getCode()).isEqualTo("INFO");
        assertThat(response.getName()).isEqualTo("Informatique");
        assertThat(response.isActive()).isFalse();
    }

    @Test
    void updateAllowsTheCurrentSpecialtyToKeepItsUniqueValues() {
        Specialty existing = specialty(12, "INFO");
        when(repository.findById(12L)).thenReturn(Optional.of(existing));
        when(repository.findByCode("INFO")).thenReturn(Optional.of(existing));
        when(repository.findByName("Specialty INFO")).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(existing)).thenReturn(existing);

        var response = service.update(12L, request("INFO", "Specialty INFO", null, true));

        assertThat(response.getId()).isEqualTo(12L);
        verify(repository).saveAndFlush(existing);
    }

    @Test
    void adminManagementRejectsEveryOtherRole() {
        for (Role role : List.of(Role.STUDENT, Role.SUPERVISOR_TEACHER, Role.INDUSTRIAL_SUPERVISOR)) {
            authenticate(role);

            assertThatThrownBy(service::findAllForAdmin)
                    .isInstanceOf(AccessDeniedException.class);
            assertThatThrownBy(() -> service.create(request("INFO", "Informatique", null, true)))
                    .isInstanceOf(AccessDeniedException.class);
            assertThatThrownBy(() -> service.update(1L, request("INFO", "Informatique", null, true)))
                    .isInstanceOf(AccessDeniedException.class);
        }
        verify(repository, never()).findAllByOrderByNameAsc();
        verify(repository, never()).saveAndFlush(any(Specialty.class));
    }

    @Test
    void activePublicCatalogRemainsReadableToOtherRoles() {
        authenticate(Role.STUDENT);
        when(repository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(specialty(1, "INFO")));

        assertThat(service.findActiveSpecialties()).hasSize(1);
        verify(repository).findByActiveTrueOrderByNameAsc();
    }

    @Test
    void adminDetailReportsMissingSpecialty() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requireByIdForAdmin(404L))
                .isInstanceOf(NoSuchElementException.class);
    }

    private SpecialtyUpsertRequest request(String code, String name, String description, Boolean active) {
        return new SpecialtyUpsertRequest(code, name, description, active);
    }

    private void authenticate(Role role) {
        var principal = principal(40L, role);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        principal, null, principal.getAuthorities()));
    }
}
