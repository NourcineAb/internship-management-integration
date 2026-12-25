package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.industrial;
import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.submission;
import static com.iit.internship.unit.service.ServiceTestFixtures.supervision;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.dto.request.DeliverableCreateRequest;
import com.iit.internship.dto.response.ProgressSubmissionIndustrialResponse;
import com.iit.internship.dto.response.ProgressSubmissionResponse;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.DeliverableType;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.ProgressSubmissionMapper;
import com.iit.internship.repository.DeliverableRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.ProgressManagementService;
import com.iit.internship.validator.ProgressAccessPolicy;
import com.iit.internship.validator.ProgressRuleValidator;

/**
 * Unit tests for the progress workflow. Repositories and the identity provider
 * are mocked; validators and mapper are the real production implementations.
 * No Spring context, no transaction proxy and no database are involved.
 */
class ProgressManagementServiceTest {

    private ProgressSubmissionRepository submissionRepository;
    private DeliverableRepository deliverableRepository;
    private InternshipRepository internshipRepository;
    private UserRepository userRepository;
    private CurrentUserProvider currentUserProvider;
    private ProgressManagementService service;

    private User studentUser;
    private Student student;
    private User teacherUser;
    private Teacher teacher;
    private Internship internship;
    private ApplicationUserPrincipal studentPrincipal;
    private ApplicationUserPrincipal teacherPrincipal;

    @BeforeEach
    void setUp() {
        submissionRepository = mock(ProgressSubmissionRepository.class);
        deliverableRepository = mock(DeliverableRepository.class);
        internshipRepository = mock(InternshipRepository.class);
        userRepository = mock(UserRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);

        service = new ProgressManagementService(
                submissionRepository,
                deliverableRepository,
                internshipRepository,
                userRepository,
                new ProgressRuleValidator(),
                new ProgressAccessPolicy(),
                currentUserProvider,
                new ProgressSubmissionMapper());

        studentUser = user(1, Role.STUDENT);
        student = student(1);
        teacherUser = user(2, Role.SUPERVISOR_TEACHER);
        teacher = teacher(2);
        internship = internship(10, student, InternshipStatus.VALIDATED,
                InternshipType.PFE, InternshipLocation.UNIVERSITY);
        internship.setSupervision(supervision(6, student, teacher));

        studentPrincipal = principal(1, Role.STUDENT);
        teacherPrincipal = principal(2, Role.SUPERVISOR_TEACHER);
        when(currentUserProvider.requirePrincipal()).thenReturn(studentPrincipal);

        when(submissionRepository.save(any(ProgressSubmission.class))).thenAnswer(invocation -> {
            ProgressSubmission saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(100L);
            }
            return saved;
        });
        when(deliverableRepository.save(any(Deliverable.class))).thenAnswer(invocation -> {
            Deliverable saved = invocation.getArgument(0);
            saved.setId(200L);
            return saved;
        });
    }

    private void stubOwnedInternship() {
        when(internshipRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));
        when(submissionRepository.findByInternshipId(10L)).thenReturn(List.of());
        when(submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                eq(10L), eq(ProgressStage.INITIAL))).thenReturn(Optional.empty());
        when(submissionRepository.countByInternshipIdAndStage(10L, ProgressStage.INITIAL)).thenReturn(0L);
    }

    private static DeliverableCreateRequest deliverableRequest() {
        return new DeliverableCreateRequest(
                DeliverableType.REPORT, "Rapport", "https://example.test/report.pdf");
    }

    @Test
    void submitForStudent_createsFirstAttemptWithNewDeliverables() {
        stubOwnedInternship();

        ProgressSubmissionResponse response = service.submitForStudent(
                10L, ProgressStage.INITIAL, "Premier jalon", 40,
                LocalDate.of(2026, 3, 1), List.of(deliverableRequest()));

        assertThat(response.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
        assertThat(response.getAttemptNumber()).isEqualTo(1);
        assertThat(response.getSubmittedById()).isEqualTo(1L);
        assertThat(response.getInternshipId()).isEqualTo(10L);
        assertThat(response.getDeliverables()).hasSize(1);
        assertThat(response.getDeliverables().get(0).getTitle()).isEqualTo("Rapport");

        ArgumentCaptor<ProgressSubmission> captor = ArgumentCaptor.forClass(ProgressSubmission.class);
        verify(submissionRepository).save(captor.capture());
        assertThat(captor.getValue().getInternship()).isSameAs(internship);
        assertThat(captor.getValue().getSubmittedBy()).isSameAs(studentUser);

        ArgumentCaptor<Deliverable> deliverableCaptor = ArgumentCaptor.forClass(Deliverable.class);
        verify(deliverableRepository).save(deliverableCaptor.capture());
        assertThat(deliverableCaptor.getValue().getProgressSubmission()).isSameAs(captor.getValue());
        verify(internshipRepository).findByIdForUpdate(10L);
    }

    @Test
    void submitForStudent_rejectsNonOwnerStudent() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(99, Role.STUDENT));
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(AccessDeniedException.class);
        verify(submissionRepository, never()).save(any());
    }

    @Test
    void submitForStudent_rejectsAdminAndIndustrialSupervisor() {
        stubOwnedInternship();
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(AccessDeniedException.class);
        verify(submissionRepository, never()).save(any());
    }

    @Test
    void submitForStudent_rejectsIneligibleInternshipStatus() {
        internship.setStatus(InternshipStatus.DRAFT);
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("VALIDATED or IN_PROGRESS");
    }

    @Test
    void submitForStudent_rejectsExcludedCompanyCombination() {
        internship.setType(InternshipType.PERFECTIONNEMENT);
        internship.setLocation(InternshipLocation.COMPANY);
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("excluded");
    }

    @Test
    void submitForStudent_rejectsExcludedCompanyInitialCombinationWithoutPersistence() {
        internship.setType(InternshipType.INITIAL);
        internship.setLocation(InternshipLocation.COMPANY);
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("excluded");

        verify(submissionRepository, never()).save(any());
        verify(deliverableRepository, never()).save(any());
    }

    @Test
    void submitForStudent_requiresValidatedInitialBeforeMidterm() {
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.MIDTERM, "Rapport", 60, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("VALIDATED INITIAL");
    }

    @Test
    void submitForStudent_requiresValidatedMidtermBeforeFinal() {
        stubOwnedInternship();
        ProgressSubmission initial = submission(101, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.VALIDATED, studentUser);
        when(submissionRepository.findByInternshipId(10L)).thenReturn(List.of(initial));

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.FINAL, "Rapport", 90, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("VALIDATED MIDTERM");
    }

    @Test
    void submitForStudent_rejectsNewAttemptWhenLatestIsSubmitted() {
        stubOwnedInternship();
        ProgressSubmission latest = submission(101, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                10L, ProgressStage.INITIAL)).thenReturn(Optional.of(latest));

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only a rejected attempt");
    }

    @Test
    void submitForStudent_allowsResubmissionAfterRejectionWithIncrementedAttempt() {
        stubOwnedInternship();
        ProgressSubmission rejected = submission(101, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.REJECTED, studentUser);
        when(submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                10L, ProgressStage.INITIAL)).thenReturn(Optional.of(rejected));
        when(submissionRepository.countByInternshipIdAndStage(10L, ProgressStage.INITIAL)).thenReturn(1L);

        ProgressSubmissionResponse response = service.submitForStudent(
                10L, ProgressStage.INITIAL, "Nouvelle tentative", 45,
                LocalDate.of(2026, 3, 2), List.of(deliverableRequest()));

        assertThat(response.getAttemptNumber()).isEqualTo(2);
        assertThat(response.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
        assertThat(rejected.getStatus()).isEqualTo(ProgressStatus.REJECTED);
    }

    @Test
    void submitForStudent_rejectsOutOfRangePercentageAndBlankDeliverable() {
        stubOwnedInternship();

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 101, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 0 and 100");

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(new DeliverableCreateRequest(DeliverableType.REPORT, " ", "https://x"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("title is required");
    }

    @Test
    void submitForStudent_rejectsMissingInternship() {
        when(internshipRepository.findByIdForUpdate(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitForStudent(
                10L, ProgressStage.INITIAL, "Rapport", 40, LocalDate.of(2026, 3, 1),
                List.of(deliverableRequest())))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Internship not found");
    }

    @Test
    void validateForTeacher_marksValidatedAndRecordsDecision() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacherUser));

        ProgressSubmissionResponse response = service.validateForTeacher(100L, "Jalon accepté");

        assertThat(response.getStatus()).isEqualTo(ProgressStatus.VALIDATED);
        assertThat(response.getDecidedById()).isEqualTo(2L);
        assertThat(response.getValidatorComment()).isEqualTo("Jalon accepté");
        verify(submissionRepository).save(attempt);
    }

    @Test
    void validateForTeacher_rejectsUnassignedTeacherAdminAndIndustrial() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(3, Role.SUPERVISOR_TEACHER));
        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(AccessDeniedException.class);
        verify(submissionRepository, never()).save(any());
    }

    @Test
    void validateForTeacher_rejectsAlreadyDecidedAttempt() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.VALIDATED, studentUser);
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacherUser));

        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only a SUBMITTED attempt");
    }

    @Test
    void rejectForTeacher_requiresNonBlankReason() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacherUser));

        assertThatThrownBy(() -> service.rejectForTeacher(100L, "  ", "À revoir"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rejection reason");
        assertThat(attempt.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
    }

    @Test
    void rejectForTeacher_marksRejectedWithReasonAndComment() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacherUser));

        ProgressSubmissionResponse response =
                service.rejectForTeacher(100L, "Livrable incomplet", "À revoir");

        assertThat(response.getStatus()).isEqualTo(ProgressStatus.REJECTED);
        assertThat(response.getRejectionReason()).isEqualTo("Livrable incomplet");
        assertThat(response.getValidatorComment()).isEqualTo("À revoir");
        verify(submissionRepository).save(attempt);
    }

    @Test
    void decisions_rejectMissingSubmissionAndMissingActor() {
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Progress submission not found");

        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(submissionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(attempt));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.validateForTeacher(100L, "OK"))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void requireByIdForStudent_returnsFullProjectionWithDeliverables() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        Deliverable deliverable = new Deliverable(internship, DeliverableType.REPORT, "Rapport", "https://x");
        deliverable.setId(200L);
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(attempt));
        when(deliverableRepository.findByProgressSubmissionId(100L)).thenReturn(List.of(deliverable));

        ProgressSubmissionResponse response = service.requireByIdForStudent(100L);

        assertThat(response.getStatus()).isEqualTo(ProgressStatus.SUBMITTED);
        assertThat(response.getSubmittedById()).isEqualTo(1L);
        assertThat(response.getDeliverables()).hasSize(1);
        verify(deliverableRepository).findByProgressSubmissionId(100L);
    }

    @Test
    void requireByIdForStudent_rejectsNonOwnerAndMissingSubmission() {
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(attempt));
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(99, Role.STUDENT));

        assertThatThrownBy(() -> service.requireByIdForStudent(100L))
                .isInstanceOf(AccessDeniedException.class);

        when(currentUserProvider.requirePrincipal()).thenReturn(studentPrincipal);
        when(submissionRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.requireByIdForStudent(999L))
                .isInstanceOf(java.util.NoSuchElementException.class);
    }

    @Test
    void requireByIdForIndustrial_returnsRestrictedProjection() {
        Company company = ServiceTestFixtures.company(3);
        internship.setCompany(company);
        internship.setIndustrialSupervisor(
                industrial(4, user(40, Role.INDUSTRIAL_SUPERVISOR), company));
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.VALIDATED, studentUser);
        attempt.setValidatorComment("Confidentiel");
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(attempt));

        ProgressSubmissionIndustrialResponse response = service.requireByIdForIndustrial(100L);

        assertThat(response.getStatus()).isEqualTo(ProgressStatus.VALIDATED);
        assertThat(response.getDeliverables()).isEmpty();
        List<String> methodNames = Arrays.stream(ProgressSubmissionIndustrialResponse.class.getMethods())
                .map(Method::getName)
                .toList();
        assertThat(methodNames).doesNotContain(
                "getDecidedById", "getValidatorComment", "getRejectionReason");
    }

    @Test
    void listByInternshipIdAndStageForStudent_usesOrderedRepositoryQuery() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        ProgressSubmission attempt = submission(100, internship, ProgressStage.INITIAL, 1,
                ProgressStatus.SUBMITTED, studentUser);
        when(submissionRepository.findByInternshipIdAndStageOrderByAttemptNumberAsc(
                10L, ProgressStage.INITIAL)).thenReturn(List.of(attempt));

        assertThat(service.listByInternshipIdAndStageForStudent(10L, ProgressStage.INITIAL))
                .hasSize(1)
                .extracting(ProgressSubmissionResponse::getAttemptNumber)
                .containsExactly(1);
        verify(submissionRepository)
                .findByInternshipIdAndStageOrderByAttemptNumberAsc(10L, ProgressStage.INITIAL);
    }

    @Test
    void latestByInternshipIdAndStageForTeacher_returnsLatestOrEmpty() {
        when(currentUserProvider.requirePrincipal()).thenReturn(teacherPrincipal);
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        ProgressSubmission attempt = submission(101, internship, ProgressStage.INITIAL, 2,
                ProgressStatus.VALIDATED, studentUser);
        when(submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                10L, ProgressStage.INITIAL)).thenReturn(Optional.of(attempt));

        assertThat(service.latestByInternshipIdAndStageForTeacher(10L, ProgressStage.INITIAL))
                .isPresent()
                .get()
                .extracting(ProgressSubmissionResponse::getAttemptNumber)
                .isEqualTo(2);

        when(submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(
                10L, ProgressStage.FINAL)).thenReturn(Optional.empty());
        assertThat(service.latestByInternshipIdAndStageForTeacher(10L, ProgressStage.FINAL)).isEmpty();
    }
}
