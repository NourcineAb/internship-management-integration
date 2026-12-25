package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.assignment;
import static com.iit.internship.unit.service.ServiceTestFixtures.company;
import static com.iit.internship.unit.service.ServiceTestFixtures.industrial;
import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.specialty;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import com.iit.internship.dto.request.InternshipCreateRequest;
import com.iit.internship.dto.request.InternshipReasonRequest;
import com.iit.internship.dto.request.InternshipUpdateRequest;
import com.iit.internship.dto.response.InternshipResponse;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipStatusHistory;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.InternshipMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStatusHistoryRepository;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.StudentSpecialtyAssignmentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.InternshipService;
import com.iit.internship.service.InternshipStatusHistoryService;
import com.iit.internship.validator.InternshipAccessPolicy;
import com.iit.internship.validator.InternshipRuleValidator;

/**
 * Unit tests for internship creation, scoped reads, DRAFT edits and status
 * transitions. Only repositories and the identity provider are mocked: the
 * validators, history service and mapper are real. Lock annotations are not
 * active because no Spring transaction proxy is created here.
 */
class InternshipServiceTest {

    private InternshipRepository internshipRepository;
    private CompanyRepository companyRepository;
    private StudentRepository studentRepository;
    private StudentSpecialtyAssignmentRepository studentSpecialtyAssignmentRepository;
    private UserRepository userRepository;
    private SupervisionAssignmentRepository supervisionAssignmentRepository;
    private IndustrialSupervisorRepository industrialSupervisorRepository;
    private InternshipStatusHistoryRepository historyRepository;
    private CurrentUserProvider currentUserProvider;
    private InternshipService service;

    private User studentUser;
    private Student student;
    private User teacherUser;
    private Teacher teacher;
    private User adminUser;
    private Specialty specialty;
    private Company company;
    private User industrialUser;
    private IndustrialSupervisor industrialSupervisor;
    private SupervisionAssignment supervision;
    private StudentSpecialtyAssignment studentSpecialtyAssignment;
    private Internship internship;

    @BeforeEach
    void setUp() {
        internshipRepository = mock(InternshipRepository.class);
        companyRepository = mock(CompanyRepository.class);
        studentRepository = mock(StudentRepository.class);
        studentSpecialtyAssignmentRepository = mock(StudentSpecialtyAssignmentRepository.class);
        userRepository = mock(UserRepository.class);
        supervisionAssignmentRepository = mock(SupervisionAssignmentRepository.class);
        industrialSupervisorRepository = mock(IndustrialSupervisorRepository.class);
        historyRepository = mock(InternshipStatusHistoryRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);

        service = new InternshipService(
                internshipRepository,
                companyRepository,
                studentRepository,
                studentSpecialtyAssignmentRepository,
                userRepository,
                supervisionAssignmentRepository,
                industrialSupervisorRepository,
                new InternshipStatusHistoryService(historyRepository),
                new InternshipRuleValidator(),
                currentUserProvider,
                new InternshipAccessPolicy(),
                new InternshipMapper());

        studentUser = user(1, Role.STUDENT);
        student = student(1);
        teacherUser = user(2, Role.SUPERVISOR_TEACHER);
        teacher = teacher(2);
        adminUser = user(9, Role.PEDAGOGICAL_ADMIN);
        specialty = specialty(11, "GL");
        company = company(3);
        industrialUser = user(40, Role.INDUSTRIAL_SUPERVISOR);
        industrialSupervisor = industrial(4, industrialUser, company);
        supervision = supervision(6, student, teacher);
        studentSpecialtyAssignment = assignment(5, student, specialty, LocalDate.of(2026, 1, 1));

        internship = internship(10, student, InternshipStatus.DRAFT,
                InternshipType.PFE, InternshipLocation.COMPANY);
        internship.setCompany(company);
        internship.setSupervision(supervision);
        internship.setIndustrialSupervisor(industrialSupervisor);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        when(internshipRepository.save(any(Internship.class))).thenAnswer(invocation -> {
            Internship saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(100L);
            }
            return saved;
        });
    }

    private static InternshipCreateRequest createRequest(
            InternshipType type, InternshipLocation location,
            Long companyId, Long supervisionId, Long industrialSupervisorId) {
        return new InternshipCreateRequest(
                "Stage PFE", "Description", LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 6, 30), type, location, companyId,
                supervisionId, industrialSupervisorId);
    }

    private InternshipCreateRequest validRequest() {
        return createRequest(InternshipType.PFE, InternshipLocation.COMPANY, 3L, 6L, 4L);
    }

    private void stubCreateDependencies() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentSpecialtyAssignmentRepository.findCovering(
                        1L, LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30)))
                .thenReturn(List.of(studentSpecialtyAssignment));
        when(companyRepository.findById(3L)).thenReturn(Optional.of(company));
        when(supervisionAssignmentRepository.findById(6L)).thenReturn(Optional.of(supervision));
        when(industrialSupervisorRepository.findById(4L)).thenReturn(Optional.of(industrialSupervisor));
        when(userRepository.findById(1L)).thenReturn(Optional.of(studentUser));
    }

    private void stubCurrentInternship(InternshipStatus fromStatus, User actor) {
        internship.setStatus(fromStatus);
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(internshipRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(internship));
        when(userRepository.findById(actor.getId())).thenReturn(Optional.of(actor));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(actor.getId(), actor.getRole()));
    }

    private void stubAdminInternship(InternshipStatus fromStatus) {
        stubCurrentInternship(fromStatus, adminUser);
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
    }

    private ArgumentCaptor<InternshipStatusHistory> captureHistorySave() {
        ArgumentCaptor<InternshipStatusHistory> captor =
                ArgumentCaptor.forClass(InternshipStatusHistory.class);
        verify(historyRepository).save(captor.capture());
        return captor;
    }

    @Test
    void createForCurrentStudent_createsDraftWithSnapshotAndCreateHistory() {
        stubCreateDependencies();

        InternshipResponse response = service.createForCurrentStudent(validRequest());

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.DRAFT);
        assertThat(response.getStudentId()).isEqualTo(1L);
        assertThat(response.getCompanyId()).isEqualTo(3L);
        assertThat(response.getTeacherId()).isEqualTo(2L);
        assertThat(response.getIndustrialSupervisorId()).isEqualTo(4L);
        assertThat(response.getSpecialtyId()).isEqualTo(11L);
        assertThat(response.getSpecialtyAcademicYear()).isEqualTo(2026);

        InternshipStatusHistory history = captureHistorySave().getValue();
        assertThat(history.getFromStatus()).isNull();
        assertThat(history.getToStatus()).isEqualTo(InternshipStatus.DRAFT);
        assertThat(history.getEventType()).isEqualTo(InternshipStatusChangeType.CREATE);
        assertThat(history.getActor()).isSameAs(studentUser);
    }

    @Test
    void createForCurrentStudent_rejectsNonStudentRequester() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));

        assertThatThrownBy(() -> service.createForCurrentStudent(validRequest()))
                .isInstanceOf(AccessDeniedException.class);
        verify(internshipRepository, never()).save(any());
    }

    @Test
    void createForCurrentStudent_enforcesTypeLocationMatrix() {
        stubCreateDependencies();

        assertThatThrownBy(() -> service.createForCurrentStudent(
                createRequest(InternshipType.PFE, InternshipLocation.COMPANY, 3L, 6L, null)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("industrial supervisor is required");

        assertThatThrownBy(() -> service.createForCurrentStudent(
                createRequest(InternshipType.PFE, InternshipLocation.UNIVERSITY, 3L, 6L, null)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("company is forbidden");
    }

    @Test
    void createForCurrentStudent_requiresSupervisorCompanyMatch() {
        IndustrialSupervisor foreign = industrial(44, user(41, Role.INDUSTRIAL_SUPERVISOR), company(99));
        stubCreateDependencies();
        when(industrialSupervisorRepository.findById(4L)).thenReturn(Optional.of(foreign));

        assertThatThrownBy(() -> service.createForCurrentStudent(validRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must belong to the internship company");
    }

    @Test
    void createForCurrentStudent_requiresSupervisionAndSnapshotToBelongToStudent() {
        stubCreateDependencies();
        SupervisionAssignment foreignSupervision =
                supervision(66, student(2), teacher(2));
        when(supervisionAssignmentRepository.findById(6L)).thenReturn(Optional.of(foreignSupervision));

        assertThatThrownBy(() -> service.createForCurrentStudent(validRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("supervision assignment must belong");
    }

    @Test
    void createForCurrentStudent_requiresCoveringSpecialtyAssignment() {
        stubCreateDependencies();
        when(studentSpecialtyAssignmentRepository.findCovering(
                        1L, LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30)))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.createForCurrentStudent(validRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("specialty assignment covering");
    }

    @Test
    void createForCurrentStudent_reportsMissingProfile() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createForCurrentStudent(validRequest()))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void findAllForCurrentPrincipal_usesRoleScopedRepositoryQueries() {
        when(internshipRepository.findAllByOrderByIdAsc()).thenReturn(List.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        assertThat(service.findAllForCurrentPrincipal()).hasSize(1);
        verify(internshipRepository).findAllByOrderByIdAsc();

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        when(internshipRepository.findByStudentIdOrderByIdAsc(1L)).thenReturn(List.of(internship));
        assertThat(service.findAllForCurrentPrincipal()).hasSize(1);
        verify(internshipRepository).findByStudentIdOrderByIdAsc(1L);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(internshipRepository.findBySupervisionTeacherIdOrderByIdAsc(2L)).thenReturn(List.of(internship));
        assertThat(service.findAllForCurrentPrincipal()).hasSize(1);
        verify(internshipRepository).findBySupervisionTeacherIdOrderByIdAsc(2L);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        when(internshipRepository.findByIndustrialSupervisorUserIdOrderByIdAsc(40L)).thenReturn(List.of(internship));
        assertThat(service.findAllForCurrentPrincipal()).hasSize(1);
        verify(internshipRepository).findByIndustrialSupervisorUserIdOrderByIdAsc(40L);
    }

    @Test
    void requireByIdForReader_returnsWhenAuthorized() {
        stubAdminInternship(InternshipStatus.DRAFT);
        assertThat(service.requireByIdForReader(10L)).isNotNull();
    }

    @Test
    void requireByIdForReader_deniesWhenUnauthorized() {
        when(internshipRepository.findById(10L)).thenReturn(Optional.of(internship));
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.STUDENT));
        assertThatThrownBy(() -> service.requireByIdForReader(10L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("A student may only access their own internship");
    }

    @Test
    void updateDetailsForCurrentPrincipal_editsAllowedFields() {
        stubCurrentInternship(InternshipStatus.DRAFT, studentUser);
        InternshipUpdateRequest request = new InternshipUpdateRequest();
        request.setTitle("New title");
        request.setDescription("New description");
        request.setStartDate(LocalDate.of(2026, 2, 1));
        request.setEndDate(LocalDate.of(2026, 7, 1));

        InternshipResponse response = service.updateDetailsForCurrentPrincipal(10L, request);

        assertThat(response.getTitle()).isEqualTo("New title");
        assertThat(response.getDescription()).isEqualTo("New description");
        assertThat(response.getStartDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(response.getEndDate()).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(response.getStatus()).isEqualTo(InternshipStatus.DRAFT);
    }

    @Test
    void updateDetailsForCurrentPrincipal_rejectsNonDraft() {
        stubCurrentInternship(InternshipStatus.SUBMITTED, studentUser);
        InternshipUpdateRequest request = new InternshipUpdateRequest();

        assertThatThrownBy(() -> service.updateDetailsForCurrentPrincipal(10L, request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only a DRAFT internship can be edited");
    }

    @Test
    void updateDetailsForCurrentPrincipal_rejectsNonOwner() {
        stubCurrentInternship(InternshipStatus.DRAFT, teacherUser);
        InternshipUpdateRequest request = new InternshipUpdateRequest();

        assertThatThrownBy(() -> service.updateDetailsForCurrentPrincipal(10L, request))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void submitForCurrentStudent_transitionsToSubmitted() {
        stubCurrentInternship(InternshipStatus.DRAFT, studentUser);

        InternshipResponse response = service.submitForCurrentStudent(10L);

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.SUBMITTED);
        assertThat(response.getTeacherId()).isEqualTo(2L);
        assertThat(response.getIndustrialSupervisorId()).isEqualTo(4L);
    }

    @Test
    void submitForCurrentStudent_rejectsNonDraft() {
        stubCurrentInternship(InternshipStatus.SUBMITTED, studentUser);

        assertThatThrownBy(() -> service.submitForCurrentStudent(10L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid internship status transition: SUBMITTED -> SUBMITTED");
    }

    @Test
    void submitForCurrentStudent_rejectsNonOwner() {
        stubCurrentInternship(InternshipStatus.DRAFT, teacherUser);

        assertThatThrownBy(() -> service.submitForCurrentStudent(10L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only a student can submit their own internship");
    }

    @Test
    void rejectForCurrentAdmin_revertsToDraft() {
        stubAdminInternship(InternshipStatus.SUBMITTED);

        InternshipReasonRequest request = new InternshipReasonRequest();
        request.setReason("Not good enough");

        InternshipResponse response = service.rejectForCurrentAdmin(10L, request);

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.DRAFT);
    }

    @Test
    void rejectForCurrentAdmin_requiresReason() {
        stubAdminInternship(InternshipStatus.SUBMITTED);

        InternshipReasonRequest request = new InternshipReasonRequest();
        request.setReason("");

        assertThatThrownBy(() -> service.rejectForCurrentAdmin(10L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("A non-blank reason is required for REJECT");
    }

    @Test
    void rejectForCurrentAdmin_rejectsNonAdmin() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.rejectForCurrentAdmin(10L, new InternshipReasonRequest()))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void validateForCurrentAdmin_transitionsToValidated() {
        stubAdminInternship(InternshipStatus.SUBMITTED);

        InternshipResponse response = service.validateForCurrentAdmin(10L);

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.VALIDATED);
    }

    @Test
    void validateForCurrentAdmin_rejectsNonAdmin() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.validateForCurrentAdmin(10L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void startForCurrentAdmin_transitionsToInProgress() {
        stubAdminInternship(InternshipStatus.VALIDATED);

        InternshipResponse response = service.startForCurrentAdmin(10L);

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.IN_PROGRESS);
    }

    @Test
    void startForCurrentAdmin_rejectsNonAdmin() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.startForCurrentAdmin(10L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void completeForCurrentAdmin_transitionsToCompleted() {
        stubAdminInternship(InternshipStatus.IN_PROGRESS);

        InternshipResponse response = service.completeForCurrentAdmin(10L);

        assertThat(response.getStatus()).isEqualTo(InternshipStatus.COMPLETED);
    }

    @Test
    void completeForCurrentAdmin_rejectsNonAdmin() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(1, Role.STUDENT));

        assertThatThrownBy(() -> service.completeForCurrentAdmin(10L))
                .isInstanceOf(AccessDeniedException.class);
    }
}