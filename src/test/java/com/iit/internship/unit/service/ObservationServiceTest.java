package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.company;
import static com.iit.internship.unit.service.ServiceTestFixtures.industrial;
import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.supervision;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.dto.request.ObservationCreateRequest;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.ObservationType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.ObservationMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.ObservationService;
import com.iit.internship.validator.InternshipAccessPolicy;

/**
 * Unit tests for observation creation and the two distinct read routes. Only
 * repositories and identity are mocked; the access policy and mapper are real.
 */
class ObservationServiceTest {

    private ObservationRepository observationRepository;
    private InternshipRepository internshipRepository;
    private UserRepository userRepository;
    private CurrentUserProvider currentUserProvider;
    private ObservationService service;

    private Student student;
    private Teacher teacher;
    private User industrialUser;
    private Internship internship;
    private Observation observation;

    @BeforeEach
    void setUp() {
        observationRepository = mock(ObservationRepository.class);
        internshipRepository = mock(InternshipRepository.class);
        userRepository = mock(UserRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);
        service = new ObservationService(
                observationRepository, internshipRepository, userRepository,
                currentUserProvider, new InternshipAccessPolicy(), new ObservationMapper());

        student = student(1);
        teacher = teacher(2);
        industrialUser = user(40, Role.INDUSTRIAL_SUPERVISOR);
        internship = internship(10, student, InternshipStatus.VALIDATED,
                InternshipType.PFE, InternshipLocation.COMPANY);
        internship.setCompany(company(3));
        internship.setSupervision(supervision(6, student, teacher));
        internship.setIndustrialSupervisor(industrial(4, industrialUser, company(3)));

        observation = new Observation(
                internship, teacher.getUser(), ObservationType.OBSERVATION, "Bon travail");
        observation.setId(60L);
        observation.setCreatedAt(Instant.parse("2026-04-01T10:00:00Z"));

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
    }

    private static ObservationCreateRequest createRequest() {
        return new ObservationCreateRequest(ObservationType.RECOMMENDATION, "Continuer ainsi");
    }

    private ArgumentCaptor<Observation> captureSavedObservation() {
        ArgumentCaptor<Observation> captor = ArgumentCaptor.forClass(Observation.class);
        verify(observationRepository).saveAndFlush(captor.capture());
        return captor;
    }

    @Test
    void findAllForReader_usesChronologicalInternshipQueryForOwner() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(observationRepository.findByInternshipIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(observation));

        assertThat(service.findAllForReader(10L))
                .hasSize(1)
                .extracting("content")
                .containsExactly("Bon travail");
        verify(observationRepository).findByInternshipIdOrderByCreatedAtDesc(10L);
    }

    @Test
    void findAllForReader_allowsAdminAndAssignedTeacherButNotForeignStudent() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThat(service.findAllForReader(10L)).isEmpty();

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        assertThat(service.findAllForReader(10L)).isEmpty();

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(99, Role.STUDENT));
        assertThatThrownBy(() -> service.findAllForReader(10L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void findAllForReader_reportsMissingInternship() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findAllForReader(10L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Internship not found");
        assertThatThrownBy(() -> service.findAllForReader(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Internship id is required");
    }

    @Test
    void findAllForSupervisorReader_filtersByAssignedTeacherAuthor() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(observationRepository.findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(10L, 2L))
                .thenReturn(List.of(observation));

        assertThat(service.findAllForSupervisorReader(10L))
                .hasSize(1)
                .extracting("authorId")
                .containsExactly(2L);
        verify(observationRepository).findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(10L, 2L);
        verify(observationRepository, never()).findByInternshipIdOrderByCreatedAtDesc(10L);
    }

    @Test
    void findAllForSupervisorReader_allowsOwningStudent() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(observationRepository.findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(10L, 2L))
                .thenReturn(List.of(observation));

        assertThat(service.findAllForSupervisorReader(10L)).hasSize(1);
    }

    @Test
    void findAllForSupervisorReader_refusesAdminAndIndustrialSupervisor() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThatThrownBy(() -> service.findAllForSupervisorReader(10L))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        assertThatThrownBy(() -> service.findAllForSupervisorReader(10L))
                .isInstanceOf(AccessDeniedException.class);
        verify(observationRepository, never())
                .findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(any(), any());
    }

    @Test
    void findAllForSupervisorReader_returnsEmptyWhenNoTeacherAssigned() {
        internship.setSupervision(null);
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));

        assertThat(service.findAllForSupervisorReader(10L)).isEmpty();
        verify(observationRepository, never())
                .findByInternshipIdAndAuthorIdOrderByCreatedAtDesc(any(), any());
    }

    @Test
    void createForCurrentIndustrialSupervisor_savesObservationForHimself() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(40L)).thenReturn(Optional.of(industrialUser));
        when(observationRepository.saveAndFlush(any(Observation.class))).thenAnswer(invocation -> {
            Observation saved = invocation.getArgument(0);
            saved.setId(61L);
            return saved;
        });

        var response = service.createForCurrentIndustrialSupervisor(10L, createRequest());

        assertThat(response.getId()).isEqualTo(61L);
        assertThat(response.getAuthorId()).isEqualTo(40L);
        assertThat(response.getType()).isEqualTo(ObservationType.RECOMMENDATION);
        assertThat(response.getContent()).isEqualTo("Continuer ainsi");

        Observation saved = captureSavedObservation().getValue();
        assertThat(saved.getInternship()).isSameAs(internship);
        assertThat(saved.getAuthor()).isSameAs(industrialUser);
        assertThat(saved.getMeeting()).isNull();
    }

    @Test
    void createForCurrentIndustrialSupervisor_refusesOtherRolesAndUnassignedSupervisor() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThatThrownBy(() -> service.createForCurrentIndustrialSupervisor(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(41, Role.INDUSTRIAL_SUPERVISOR));
        assertThatThrownBy(() -> service.createForCurrentIndustrialSupervisor(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned");
        verify(observationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createForCurrentIndustrialSupervisor_reportsMissingResources() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        when(internshipRepository.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createForCurrentIndustrialSupervisor(10L, createRequest()))
                .isInstanceOf(NoSuchElementException.class);

        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(40L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createForCurrentIndustrialSupervisor(10L, createRequest()))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Actor user not found");
        verify(observationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createForCurrentSupervisorTeacher_savesObservationForAssignedInternship() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher.getUser()));
        when(observationRepository.saveAndFlush(any(Observation.class))).thenAnswer(invocation -> {
            Observation saved = invocation.getArgument(0);
            saved.setId(62L);
            return saved;
        });

        var response = service.createForCurrentSupervisorTeacher(10L, createRequest());

        assertThat(response.getId()).isEqualTo(62L);
        assertThat(response.getAuthorId()).isEqualTo(2L);
        assertThat(response.getType()).isEqualTo(ObservationType.RECOMMENDATION);
        Observation saved = captureSavedObservation().getValue();
        assertThat(saved.getAuthor()).isSameAs(teacher.getUser());
        assertThat(saved.getInternship()).isSameAs(internship);
    }

    @Test
    void createForCurrentSupervisorTeacher_refusesOtherRolesAndUnassignedTeacher() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        assertThatThrownBy(() -> service.createForCurrentSupervisorTeacher(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only a supervisor teacher");

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(3, Role.SUPERVISOR_TEACHER));
        assertThatThrownBy(() -> service.createForCurrentSupervisorTeacher(10L, createRequest()))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("assigned internships");
        verify(observationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createForCurrentSupervisorTeacher_reportsMissingActorUser() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createForCurrentSupervisorTeacher(10L, createRequest()))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Actor user not found");
        verify(observationRepository, never()).saveAndFlush(any());
    }
}
