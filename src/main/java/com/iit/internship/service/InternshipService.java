package com.iit.internship.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.InternshipCreateRequest;
import com.iit.internship.dto.request.InternshipReasonRequest;
import com.iit.internship.dto.request.InternshipUpdateRequest;
import com.iit.internship.dto.response.IndustrialSupervisorOptionResponse;
import com.iit.internship.dto.response.InternshipResponse;
import com.iit.internship.dto.response.InternshipStatusHistoryResponse;
import com.iit.internship.dto.response.SupervisionAssignmentOptionResponse;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipStatusChangeType;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.InternshipMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.StudentSpecialtyAssignmentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.validator.InternshipAccessPolicy;
import com.iit.internship.validator.InternshipRuleValidator;

/**
 * Internship creation, editing and lifecycle transitions.
 *
 * <p>The original entity-returning methods keep their existing signature and
 * business behaviour. The REST-facing methods added below wrap them with
 * authentication, role/ownership checks and DTO mapping. All identity and role
 * values come from {@link CurrentUserProvider}; clients never supply a user id,
 * student id, actor, role or status. Business rules remain owned solely by
 * {@link InternshipRuleValidator}.
 */
@Service
@Transactional(readOnly = true)
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final StudentSpecialtyAssignmentRepository studentSpecialtyAssignmentRepository;
    private final UserRepository userRepository;
    private final SupervisionAssignmentRepository supervisionAssignmentRepository;
    private final IndustrialSupervisorRepository industrialSupervisorRepository;
    private final InternshipStatusHistoryService historyService;
    private final InternshipRuleValidator ruleValidator;
    private final CurrentUserProvider currentUserProvider;
    private final InternshipAccessPolicy accessPolicy;
    private final InternshipMapper internshipMapper;

    public InternshipService(
            InternshipRepository internshipRepository,
            CompanyRepository companyRepository,
            StudentRepository studentRepository,
            StudentSpecialtyAssignmentRepository studentSpecialtyAssignmentRepository,
            UserRepository userRepository,
            SupervisionAssignmentRepository supervisionAssignmentRepository,
            IndustrialSupervisorRepository industrialSupervisorRepository,
            InternshipStatusHistoryService historyService,
            InternshipRuleValidator ruleValidator,
            CurrentUserProvider currentUserProvider,
            InternshipAccessPolicy accessPolicy,
            InternshipMapper internshipMapper) {
        this.internshipRepository = internshipRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.studentSpecialtyAssignmentRepository = studentSpecialtyAssignmentRepository;
        this.userRepository = userRepository;
        this.supervisionAssignmentRepository = supervisionAssignmentRepository;
        this.industrialSupervisorRepository = industrialSupervisorRepository;
        this.historyService = historyService;
        this.ruleValidator = ruleValidator;
        this.currentUserProvider = currentUserProvider;
        this.accessPolicy = accessPolicy;
        this.internshipMapper = internshipMapper;
    }

    /**
     * Creates a DRAFT internship with its immutable specialty snapshot and
     * records the CREATE history event in the same transaction.
     */
    private Internship create(
            String title,
            String description,
            LocalDate startDate,
            LocalDate endDate,
            Long studentId,
            InternshipType type,
            InternshipLocation location,
            Long companyId,
            Long supervisionId,
            Long industrialSupervisorId,
            Long actorUserId) {
        Student student = requireStudent(studentId);
        Company company = companyId == null ? null : requireCompany(companyId);
        SupervisionAssignment supervision =
                supervisionId == null ? null : requireSupervision(supervisionId);
        IndustrialSupervisor industrialSupervisor =
                industrialSupervisorId == null ? null : requireIndustrialSupervisor(industrialSupervisorId);
        StudentSpecialtyAssignment specialtyAssignment = resolveSpecialtyAssignment(student, startDate, endDate);
        User actor = resolveActor(actorUserId);

        ruleValidator.validateRequiredFields(title, startDate, endDate, student, type, location);
        ruleValidator.validateMatrix(type, location, supervision, industrialSupervisor);
        ruleValidator.validateCompany(location, company, industrialSupervisor);
        ruleValidator.validateSupervisionStudent(student, supervision);
        ruleValidator.validateSpecialtySnapshot(student, startDate, endDate, specialtyAssignment);

        Internship internship = new Internship(
                title, startDate, endDate, student, company, type, location);
        internship.setDescription(description);
        internship.setSupervision(supervision);
        internship.setIndustrialSupervisor(industrialSupervisor);
        internship.setStudentSpecialtyAssignment(specialtyAssignment);
        internship.setStatus(InternshipStatus.DRAFT);

        Internship saved = internshipRepository.save(internship);
        historyService.record(
                saved, null, InternshipStatus.DRAFT, InternshipStatusChangeType.CREATE, null, actor);
        return saved;
    }

    /**
     * Edits scalar details of a DRAFT internship only; cancelled and later
     * stage internships remain read-only here.
     */
    private Internship updateDetails(
            Long internshipId,
            String title,
            String description,
            LocalDate startDate,
            LocalDate endDate) {
        Internship internship = requireById(internshipId);
        ruleValidator.assertNotCancelled(internship);
        if (internship.getStatus() != InternshipStatus.DRAFT) {
            throw new IllegalStateException("Only a DRAFT internship can be edited");
        }

        ruleValidator.validateRequiredFields(
                title,
                startDate,
                endDate,
                internship.getStudent(),
                internship.getType(),
                internship.getLocation());

        internship.setTitle(title);
        internship.setDescription(description);
        internship.setStartDate(startDate);
        internship.setEndDate(endDate);
        return internship;
    }

    private Internship submit(Long internshipId, Long actorUserId) {
        return transition(
                internshipId, InternshipStatus.SUBMITTED, InternshipStatusChangeType.SUBMIT, null, actorUserId);
    }

    /**
     * Rejects a submitted application back to DRAFT with a mandatory reason.
     */
    private Internship reject(Long internshipId, String reason, Long actorUserId) {
        ruleValidator.assertReason(reason, "REJECT");
        return transition(
                internshipId, InternshipStatus.DRAFT, InternshipStatusChangeType.REJECT, reason, actorUserId);
    }

    private Internship validate(Long internshipId, Long actorUserId) {
        return transition(
                internshipId, InternshipStatus.VALIDATED, InternshipStatusChangeType.VALIDATE, null, actorUserId);
    }

    private Internship start(Long internshipId, Long actorUserId) {
        return transition(
                internshipId, InternshipStatus.IN_PROGRESS, InternshipStatusChangeType.START, null, actorUserId);
    }

    private Internship complete(Long internshipId, Long actorUserId) {
        return transition(
                internshipId, InternshipStatus.COMPLETED, InternshipStatusChangeType.COMPLETE, null, actorUserId);
    }

    /**
     * Cancels a non-terminal internship with a mandatory reason. All prior
     * data and history are preserved.
     */
    private Internship cancel(Long internshipId, String reason, Long actorUserId) {
        ruleValidator.assertReason(reason, "CANCEL");
        return transition(
                internshipId, InternshipStatus.CANCELLED, InternshipStatusChangeType.CANCEL, reason, actorUserId);
    }

    private Internship transition(
            Long internshipId,
            InternshipStatus toStatus,
            InternshipStatusChangeType eventType,
            String reason,
            Long actorUserId) {
        Internship internship = requireById(internshipId);
        ruleValidator.assertNotCancelled(internship);
        InternshipStatus fromStatus = internship.getStatus();
        ruleValidator.assertTransition(fromStatus, toStatus);
        User actor = resolveActor(actorUserId);

        internship.setStatus(toStatus);
        historyService.record(internship, fromStatus, toStatus, eventType, reason, actor);
        return internship;
    }

    private Internship requireById(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + id));
    }

    private List<Internship> listByStudentId(Long studentId) {
        return internshipRepository.findByStudentId(studentId);
    }

    private List<Internship> listByCompanyId(Long companyId) {
        return internshipRepository.findByCompanyId(companyId);
    }

    private List<Internship> listByStatus(InternshipStatus status) {
        return internshipRepository.findByStatus(status);
    }

    private List<Internship> listByType(InternshipType type) {
        return internshipRepository.findByType(type);
    }

    private List<Internship> listByLocation(InternshipLocation location) {
        return internshipRepository.findByLocation(location);
    }

    private List<Internship> listBySupervisionId(Long supervisionId) {
        return internshipRepository.findBySupervisionId(supervisionId);
    }

    private List<Internship> listByIndustrialSupervisorId(Long industrialSupervisorId) {
        return internshipRepository.findByIndustrialSupervisorId(industrialSupervisorId);
    }

    // ------------------------------------------------------------------
    // Secured REST-facing operations.
    //
    // Each method performs access control first, then delegates to the existing
    // business method above so no rule is duplicated here. The locked lookup is
    // taken inside the same transaction before delegation for state changes.
    // ------------------------------------------------------------------

    /** Selectable supervision assignments for the authenticated student only. */
    @Transactional(readOnly = true)
    public List<SupervisionAssignmentOptionResponse> listCurrentStudentSupervisionOptions() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertStudentCreator(principal);
        return supervisionAssignmentRepository
                .findByStudentIdOrderByAcademicYearDescIdDesc(principal.getUserId())
                .stream()
                .map(assignment -> {
                    Teacher teacher = assignment.getTeacher();
                    User teacherUser = teacher == null ? null : teacher.getUser();
                    return new SupervisionAssignmentOptionResponse(
                            assignment.getId(),
                            teacher == null ? null : teacher.getId(),
                            teacherUser == null ? null : teacherUser.getFirstName(),
                            teacherUser == null ? null : teacherUser.getLastName(),
                            assignment.getAcademicYear());
                })
                .toList();
    }

    /** Industrial supervisors attached to an existing company. */
    @Transactional(readOnly = true)
    public List<IndustrialSupervisorOptionResponse> listIndustrialSupervisorsForCompany(Long companyId) {
        Company company = requireCompany(companyId);
        return industrialSupervisorRepository.findByCompanyId(company.getId()).stream()
                .sorted(Comparator.comparing(
                        IndustrialSupervisor::getName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .map(supervisor -> new IndustrialSupervisorOptionResponse(
                        supervisor.getId(),
                        supervisor.getName(),
                        supervisor.getEmail(),
                        supervisor.getPosition(),
                        company.getId()))
                .toList();
    }

    /** Creation for the authenticated student himself; identity comes from the principal. */
    @Transactional
    public InternshipResponse createForCurrentStudent(InternshipCreateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertStudentCreator(principal);

        Internship internship = create(
                request.getTitle(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                principal.getUserId(),
                request.getType(),
                request.getLocation(),
                request.getCompanyId(),
                request.getSupervisionId(),
                request.getIndustrialSupervisorId(),
                principal.getUserId());
        return internshipMapper.toResponse(internship);
    }

    /** Role-scoped listing, deterministically ordered by id. */
    @Transactional(readOnly = true)
    public List<InternshipResponse> findAllForCurrentPrincipal() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Role role = accessPolicy.requireKnownRole(principal);
        List<Internship> internships = switch (role) {
            case PEDAGOGICAL_ADMIN -> internshipRepository.findAllByOrderByIdAsc();
            case STUDENT -> internshipRepository.findByStudentIdOrderByIdAsc(principal.getUserId());
            case SUPERVISOR_TEACHER ->
                    internshipRepository.findBySupervisionTeacherIdOrderByIdAsc(principal.getUserId());
            case INDUSTRIAL_SUPERVISOR ->
                    internshipRepository.findByIndustrialSupervisorUserIdOrderByIdAsc(principal.getUserId());
        };
        return internshipMapper.toResponses(internships);
    }

    @Transactional(readOnly = true)
    public InternshipResponse requireByIdForReader(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireById(requireValidId(internshipId));
        accessPolicy.assertCanRead(principal, internship);
        return internshipMapper.toResponse(internship);
    }

    /** Existing DRAFT-only detail edit, limited to the owner or a pedagogical admin. */
    @Transactional
    public InternshipResponse updateDetailsForCurrentPrincipal(
            Long internshipId, InternshipUpdateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireLockedById(requireValidId(internshipId));
        accessPolicy.assertCanEditDetails(principal, internship);
        Internship updated = updateDetails(
                internshipId,
                request.getTitle(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate());
        return internshipMapper.toResponse(updated);
    }

    @Transactional
    public InternshipResponse submitForCurrentStudent(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = requireLockedById(requireValidId(internshipId));
        accessPolicy.assertStudentOwner(principal, internship);
        return internshipMapper.toResponse(submit(internshipId, principal.getUserId()));
    }

    @Transactional
    public InternshipResponse rejectForCurrentAdmin(
            Long internshipId, InternshipReasonRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        requireLockedById(requireValidId(internshipId));
        return internshipMapper.toResponse(
                reject(internshipId, request.getReason(), principal.getUserId()));
    }

    @Transactional
    public InternshipResponse validateForCurrentAdmin(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        requireLockedById(requireValidId(internshipId));
        return internshipMapper.toResponse(validate(internshipId, principal.getUserId()));
    }

    @Transactional
    public InternshipResponse startForCurrentAdmin(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        requireLockedById(requireValidId(internshipId));
        return internshipMapper.toResponse(start(internshipId, principal.getUserId()));
    }

    @Transactional
    public InternshipResponse completeForCurrentAdmin(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        requireLockedById(requireValidId(internshipId));
        return internshipMapper.toResponse(complete(internshipId, principal.getUserId()));
    }

    @Transactional
    public InternshipResponse cancelForCurrentAdmin(
            Long internshipId, InternshipReasonRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        requireLockedById(requireValidId(internshipId));
        return internshipMapper.toResponse(
                cancel(internshipId, request.getReason(), principal.getUserId()));
    }

    /** Append-only history, readable only within the caller's normal read scope. */
    @Transactional(readOnly = true)
    public List<InternshipStatusHistoryResponse> listStatusHistoryForReader(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Long id = requireValidId(internshipId);
        Internship internship = requireById(id);
        accessPolicy.assertCanRead(principal, internship);
        return historyService.listByInternshipIdOrderByOccurredAtDesc(id).stream()
                .map(internshipMapper::toHistoryResponse)
                .toList();
    }

    private Long requireValidId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Internship id is required");
        }
        return id;
    }

    /** Pessimistic lock for concurrent state changes, reusing the repository query. */
    private Internship requireLockedById(Long id) {
        return internshipRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + id));
    }

    private User resolveActor(Long actorUserId) {
        if (actorUserId == null) {
            return null;
        }
        return userRepository.findById(actorUserId)
                .orElseThrow(() -> new NoSuchElementException("Actor user not found: " + actorUserId));
    }

    private Student requireStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));
    }

    private StudentSpecialtyAssignment resolveSpecialtyAssignment(
            Student student, LocalDate startDate, LocalDate endDate) {
        if (student == null || student.getId() == null || startDate == null || endDate == null) {
            return null;
        }
        return studentSpecialtyAssignmentRepository
                .findCovering(student.getId(), startDate, endDate)
                .stream()
                .findFirst()
                .orElse(null);
    }

    private Company requireCompany(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Company not found: " + id));
    }

    private SupervisionAssignment requireSupervision(Long id) {
        return supervisionAssignmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Supervision assignment not found: " + id));
    }

    private IndustrialSupervisor requireIndustrialSupervisor(Long id) {
        return industrialSupervisorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Industrial supervisor not found: " + id));
    }
}
