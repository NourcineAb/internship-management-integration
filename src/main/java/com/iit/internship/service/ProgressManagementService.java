package com.iit.internship.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.DeliverableCreateRequest;
import com.iit.internship.dto.response.ProgressSubmissionIndustrialResponse;
import com.iit.internship.dto.response.ProgressSubmissionResponse;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.User;
import com.iit.internship.mapper.ProgressSubmissionMapper;
import com.iit.internship.repository.DeliverableRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.validator.ProgressAccessPolicy;
import com.iit.internship.validator.ProgressRuleValidator;

/**
 * Progress submission and academic decision workflow. Attempts are append-only:
 * a resubmission inserts a new row and never touches an earlier attempt.
 *
 * <p>The acting user is no longer a parameter: it is read exclusively from the
 * authenticated principal. Public methods are role-specific so no generic read
 * can bypass the approved access matrix. All public methods return DTOs mapped
 * inside their transaction; no JPA entity is returned.
 */
@Service
@Transactional(readOnly = true)
public class ProgressManagementService {

    private final ProgressSubmissionRepository submissionRepository;
    private final DeliverableRepository deliverableRepository;
    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;
    private final ProgressRuleValidator ruleValidator;
    private final ProgressAccessPolicy accessPolicy;
    private final CurrentUserProvider currentUserProvider;
    private final ProgressSubmissionMapper mapper;

    public ProgressManagementService(
            ProgressSubmissionRepository submissionRepository,
            DeliverableRepository deliverableRepository,
            InternshipRepository internshipRepository,
            UserRepository userRepository,
            ProgressRuleValidator ruleValidator,
            ProgressAccessPolicy accessPolicy,
            CurrentUserProvider currentUserProvider,
            ProgressSubmissionMapper mapper) {
        this.submissionRepository = submissionRepository;
        this.deliverableRepository = deliverableRepository;
        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
        this.ruleValidator = ruleValidator;
        this.accessPolicy = accessPolicy;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    /**
     * Student submission only. Creates a new SUBMITTED attempt and attaches its
     * deliverables in one transaction. The internship row is locked before the
     * attempt number is computed so concurrent submissions cannot choose the
     * same number. Client deliverable input is converted here, inside the
     * transaction, into brand-new entities bound to the managed locked
     * internship: no detached proxy and no existing deliverable is ever
     * reassigned. All business checks stay in the validators.
     */
    @Transactional
    public ProgressSubmissionResponse submitForStudent(
            Long internshipId,
            ProgressStage stage,
            String summary,
            Integer progressPercentage,
            LocalDate reportedAt,
            List<DeliverableCreateRequest> deliverableRequests) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Internship internship = internshipRepository.findByIdForUpdate(internshipId)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + internshipId));
        accessPolicy.assertStudentOwner(principal, internship);
        User actor = requireUser(principal.getUserId());

        ruleValidator.assertInternshipEligible(internship);
        ruleValidator.assertStudent(actor, internship);
        ruleValidator.assertPercentage(progressPercentage);
        List<Deliverable> deliverables = toNewDeliverables(deliverableRequests, internship);
        ruleValidator.assertDeliverables(deliverables, internship);
        ruleValidator.assertStageOrder(stage, submissionRepository.findByInternshipId(internshipId));
        ruleValidator.assertNewAttemptAllowed(
                submissionRepository
                        .findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(internshipId, stage)
                        .orElse(null));

        long existingAttempts = submissionRepository.countByInternshipIdAndStage(internshipId, stage);
        if (existingAttempts >= Integer.MAX_VALUE) {
            throw new IllegalStateException(
                    "Attempt number limit reached for internship " + internshipId + " and stage " + stage);
        }
        int attemptNumber = (int) existingAttempts + 1;
        ProgressSubmission submission = new ProgressSubmission(
                internship,
                stage,
                attemptNumber,
                ProgressStatus.SUBMITTED,
                summary,
                progressPercentage,
                reportedAt,
                Instant.now(),
                actor);
        ProgressSubmission saved = submissionRepository.save(submission);

        List<Deliverable> savedDeliverables = new ArrayList<>(deliverables.size());
        for (Deliverable deliverable : deliverables) {
            deliverable.setProgressSubmission(saved);
            savedDeliverables.add(deliverableRepository.save(deliverable));
        }
        return mapper.toResponse(saved, savedDeliverables);
    }

    /** Academic decision by the assigned teacher only. */
    @Transactional
    public ProgressSubmissionResponse validateForTeacher(Long submissionId, String validatorComment) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        ProgressSubmission submission = requireSubmissionForUpdate(submissionId);
        Internship internship = submission.getInternship();
        accessPolicy.assertTeacherAssignee(principal, internship);
        User actor = requireUser(principal.getUserId());

        ruleValidator.assertInternshipEligible(internship);
        ruleValidator.assertDecisionAuthority(actor, internship);
        ruleValidator.assertDecisionAllowed(submission);

        submission.setStatus(ProgressStatus.VALIDATED);
        submission.setDecidedAt(Instant.now());
        submission.setDecidedBy(internship.getSupervision().getTeacher());
        submission.setValidatorComment(validatorComment);
        ProgressSubmission updated = submissionRepository.save(submission);
        return mapper.toResponse(updated, deliverablesOf(updated));
    }

    /** Academic decision by the assigned teacher only. */
    @Transactional
    public ProgressSubmissionResponse rejectForTeacher(
            Long submissionId, String reason, String validatorComment) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        ProgressSubmission submission = requireSubmissionForUpdate(submissionId);
        Internship internship = submission.getInternship();
        accessPolicy.assertTeacherAssignee(principal, internship);
        User actor = requireUser(principal.getUserId());

        ruleValidator.assertInternshipEligible(internship);
        ruleValidator.assertDecisionAuthority(actor, internship);
        ruleValidator.assertDecisionAllowed(submission);
        ruleValidator.assertRejectionReason(reason);

        submission.setStatus(ProgressStatus.REJECTED);
        submission.setDecidedAt(Instant.now());
        submission.setDecidedBy(internship.getSupervision().getTeacher());
        submission.setRejectionReason(reason);
        submission.setValidatorComment(validatorComment);
        ProgressSubmission updated = submissionRepository.save(submission);
        return mapper.toResponse(updated, deliverablesOf(updated));
    }

    /** Full DTO, owning student only. */
    public ProgressSubmissionResponse requireByIdForStudent(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        ProgressSubmission submission = requireSubmission(id);
        accessPolicy.assertStudentOwner(principal, submission.getInternship());
        return mapper.toResponse(submission, deliverablesOf(submission));
    }

    /** Full DTO, owning student only. */
    public List<ProgressSubmissionResponse> listByInternshipIdForStudent(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertStudentOwner(principal, requireInternship(internshipId));
        return toFullResponses(
                submissionRepository.findByInternshipIdOrderByStageAscAttemptNumberAsc(internshipId));
    }

    /** Full DTO, owning student only. */
    public List<ProgressSubmissionResponse> listByInternshipIdAndStageForStudent(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertStudentOwner(principal, requireInternship(internshipId));
        return toFullResponses(
                submissionRepository.findByInternshipIdAndStageOrderByAttemptNumberAsc(internshipId, stage));
    }

    /** Full DTO, owning student only. */
    public Optional<ProgressSubmissionResponse> latestByInternshipIdAndStageForStudent(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertStudentOwner(principal, requireInternship(internshipId));
        return submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(internshipId, stage)
                .map(submission -> mapper.toResponse(submission, deliverablesOf(submission)));
    }

    /** Full DTO, assigned academic supervisor only. */
    public ProgressSubmissionResponse requireByIdForTeacher(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        ProgressSubmission submission = requireSubmission(id);
        accessPolicy.assertTeacherAssignee(principal, submission.getInternship());
        return mapper.toResponse(submission, deliverablesOf(submission));
    }

    /** Full DTO, assigned academic supervisor only. */
    public List<ProgressSubmissionResponse> listByInternshipIdForTeacher(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertTeacherAssignee(principal, requireInternship(internshipId));
        return toFullResponses(
                submissionRepository.findByInternshipIdOrderByStageAscAttemptNumberAsc(internshipId));
    }

    /** Full DTO, assigned academic supervisor only. */
    public List<ProgressSubmissionResponse> listByInternshipIdAndStageForTeacher(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertTeacherAssignee(principal, requireInternship(internshipId));
        return toFullResponses(
                submissionRepository.findByInternshipIdAndStageOrderByAttemptNumberAsc(internshipId, stage));
    }

    /** Full DTO, assigned academic supervisor only. */
    public Optional<ProgressSubmissionResponse> latestByInternshipIdAndStageForTeacher(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertTeacherAssignee(principal, requireInternship(internshipId));
        return submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(internshipId, stage)
                .map(submission -> mapper.toResponse(submission, deliverablesOf(submission)));
    }

    /** Restricted projection for the assigned industrial supervisor only. */
    public ProgressSubmissionIndustrialResponse requireByIdForIndustrial(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        ProgressSubmission submission = requireSubmission(id);
        accessPolicy.assertIndustrialAssignee(principal, submission.getInternship());
        return mapper.toIndustrialResponse(submission, deliverablesOf(submission));
    }

    /** Restricted projection for the assigned industrial supervisor only. */
    public List<ProgressSubmissionIndustrialResponse> listByInternshipIdForIndustrial(Long internshipId) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertIndustrialAssignee(principal, requireInternship(internshipId));
        return toIndustrialResponses(
                submissionRepository.findByInternshipIdOrderByStageAscAttemptNumberAsc(internshipId));
    }

    /** Restricted projection for the assigned industrial supervisor only. */
    public List<ProgressSubmissionIndustrialResponse> listByInternshipIdAndStageForIndustrial(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertIndustrialAssignee(principal, requireInternship(internshipId));
        return toIndustrialResponses(
                submissionRepository.findByInternshipIdAndStageOrderByAttemptNumberAsc(internshipId, stage));
    }

    /** Restricted projection for the assigned industrial supervisor only. */
    public Optional<ProgressSubmissionIndustrialResponse> latestByInternshipIdAndStageForIndustrial(
            Long internshipId, ProgressStage stage) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertIndustrialAssignee(principal, requireInternship(internshipId));
        return submissionRepository.findFirstByInternshipIdAndStageOrderByAttemptNumberDesc(internshipId, stage)
                .map(submission -> mapper.toIndustrialResponse(submission, deliverablesOf(submission)));
    }

    private Internship requireInternship(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Internship not found: " + id));
    }

    private ProgressSubmission requireSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Progress submission not found: " + id));
    }

    private ProgressSubmission requireSubmissionForUpdate(Long id) {
        return submissionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Progress submission not found: " + id));
    }

    private List<ProgressSubmissionResponse> toFullResponses(List<ProgressSubmission> submissions) {
        List<ProgressSubmissionResponse> responses = new ArrayList<>(submissions.size());
        for (ProgressSubmission submission : submissions) {
            responses.add(mapper.toResponse(submission, deliverablesOf(submission)));
        }
        return responses;
    }

    private List<ProgressSubmissionIndustrialResponse> toIndustrialResponses(
            List<ProgressSubmission> submissions) {
        List<ProgressSubmissionIndustrialResponse> responses = new ArrayList<>(submissions.size());
        for (ProgressSubmission submission : submissions) {
            responses.add(mapper.toIndustrialResponse(submission, deliverablesOf(submission)));
        }
        return responses;
    }

    private List<Deliverable> deliverablesOf(ProgressSubmission submission) {
        if (submission == null || submission.getId() == null) {
            return List.of();
        }
        return deliverableRepository.findByProgressSubmissionId(submission.getId());
    }

    /**
     * Converts client input into brand-new entities bound to the managed,
     * locked internship. Called from the submission transaction so the
     * internship reference and the later saves share one persistence context.
     * A null entry is preserved as null so the existing validator stays the
     * single owner of the null-element rule.
     */
    private List<Deliverable> toNewDeliverables(
            List<DeliverableCreateRequest> requests, Internship internship) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }
        List<Deliverable> deliverables = new ArrayList<>(requests.size());
        for (DeliverableCreateRequest request : requests) {
            deliverables.add(request == null
                    ? null
                    : new Deliverable(
                            internship,
                            request.getType(),
                            request.getTitle(),
                            request.getUrl()));
        }
        return deliverables;
    }

    /** Loads the acting user by the id obtained from the authenticated principal. */
    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
    }
}
