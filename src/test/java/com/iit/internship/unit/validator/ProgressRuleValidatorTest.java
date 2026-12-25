package com.iit.internship.unit.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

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
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.validator.ProgressRuleValidator;

/**
 * Unit tests for the pure progress business rules.
 *
 * <p>No Spring context, no Mockito and no database: only real entities built in
 * memory are passed to a directly instantiated validator.
 */
class ProgressRuleValidatorTest {

    private final ProgressRuleValidator validator = new ProgressRuleValidator();

    private static User user(long id, Role role) {
        User user = new User("user" + id + "@test.local", "hash", "First", "Last", role);
        user.setId(id);
        return user;
    }

    private static Student student(long id) {
        Student student = new Student(user(id, Role.STUDENT), "STU-" + id);
        student.setId(id);
        return student;
    }

    private static Teacher teacher(long id) {
        Teacher teacher = new Teacher(user(id, Role.SUPERVISOR_TEACHER));
        teacher.setId(id);
        return teacher;
    }

    private static Internship internship(long internshipId, Student student, InternshipStatus status,
            InternshipType type, InternshipLocation location) {
        Internship internship = new Internship(
                "Internship " + internshipId,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                student,
                null,
                type,
                location);
        internship.setId(internshipId);
        internship.setStatus(status);
        return internship;
    }

    private static Internship eligibleInternship(long internshipId, long studentId) {
        return internship(internshipId, student(studentId), InternshipStatus.VALIDATED,
                InternshipType.PFA, InternshipLocation.COMPANY);
    }

    private static ProgressSubmission submission(ProgressStage stage, Integer attemptNumber, ProgressStatus status) {
        return new ProgressSubmission(
                eligibleInternship(999L, 999L),
                stage,
                attemptNumber,
                status,
                "Summary",
                50,
                LocalDate.of(2026, 3, 1),
                Instant.parse("2026-03-01T10:00:00Z"),
                user(999L, Role.STUDENT));
    }

    private static Deliverable deliverable(Internship internship, String title, String url) {
        return new Deliverable(internship, DeliverableType.REPORT, title, url);
    }

    @Nested
    class InternshipEligibility {

        @Test
        void assertInternshipEligible_acceptsValidatedAndInProgressInternships() {
            for (InternshipStatus status : List.of(InternshipStatus.VALIDATED, InternshipStatus.IN_PROGRESS)) {
                Internship internship = internship(1L, student(10L), status,
                        InternshipType.PFA, InternshipLocation.COMPANY);
                assertThatCode(() -> validator.assertInternshipEligible(internship))
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void isEligible_returnsFalseForNullInternship() {
            assertThat(validator.isEligible(null)).isFalse();
        }

        @Test
        void isEligible_returnsFalseForCompanyInitialInternship() {
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.INITIAL, InternshipLocation.COMPANY);
            assertThat(validator.isEligible(internship)).isFalse();
        }

        @Test
        void isEligible_returnsFalseForCompanyPerfectionnementInternship() {
            Internship internship = internship(1L, student(10L), InternshipStatus.IN_PROGRESS,
                    InternshipType.PERFECTIONNEMENT, InternshipLocation.COMPANY);
            assertThat(validator.isEligible(internship)).isFalse();
        }

        @Test
        void isEligible_returnsTrueForUniversityInitialWhenValidated() {
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
            assertThat(validator.isEligible(internship)).isTrue();
        }

        @Test
        void isEligible_returnsTrueForCompanyPfaWhenInProgress() {
            Internship internship = internship(1L, student(10L), InternshipStatus.IN_PROGRESS,
                    InternshipType.PFA, InternshipLocation.COMPANY);
            assertThat(validator.isEligible(internship)).isTrue();
        }

        @Test
        void isEligible_returnsTrueForCompanyPfeWhenValidated() {
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.PFE, InternshipLocation.COMPANY);
            assertThat(validator.isEligible(internship)).isTrue();
        }

        @Test
        void isEligible_returnsFalseForUntrackedStatuses() {
            for (InternshipStatus status : List.of(
                    InternshipStatus.DRAFT,
                    InternshipStatus.SUBMITTED,
                    InternshipStatus.COMPLETED,
                    InternshipStatus.CANCELLED)) {
                Internship internship = internship(1L, student(10L), status,
                        InternshipType.PFA, InternshipLocation.COMPANY);
                assertThat(validator.isEligible(internship)).isFalse();
            }
        }

        @Test
        void assertInternshipEligible_rejectsNullInternship() {
            assertThatThrownBy(() -> validator.assertInternshipEligible(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Internship is required");
        }

        @Test
        void assertInternshipEligible_rejectsStatusesOutsideValidatedAndInProgress() {
            for (InternshipStatus status : List.of(
                    InternshipStatus.DRAFT,
                    InternshipStatus.SUBMITTED,
                    InternshipStatus.COMPLETED,
                    InternshipStatus.CANCELLED)) {
                Internship internship = internship(1L, student(10L), status,
                        InternshipType.PFA, InternshipLocation.COMPANY);
                assertThatThrownBy(() -> validator.assertInternshipEligible(internship))
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("VALIDATED or IN_PROGRESS");
            }
        }

        @Test
        void assertInternshipEligible_rejectsCompanyInitialInternship() {
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.INITIAL, InternshipLocation.COMPANY);
            assertThatThrownBy(() -> validator.assertInternshipEligible(internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("excluded from academic progress tracking");
        }

        @Test
        void assertInternshipEligible_rejectsCompanyPerfectionnementInternship() {
            Internship internship = internship(1L, student(10L), InternshipStatus.IN_PROGRESS,
                    InternshipType.PERFECTIONNEMENT, InternshipLocation.COMPANY);
            assertThatThrownBy(() -> validator.assertInternshipEligible(internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("excluded from academic progress tracking");
        }

        @Test
        void assertInternshipEligible_acceptsUniversityInitialInternship() {
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
            assertThatCode(() -> validator.assertInternshipEligible(internship))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    class StudentSubmission {

        @Test
        void assertStudent_acceptsOwningStudent() {
            User actor = user(10L, Role.STUDENT);
            Internship internship = internship(1L, student(10L), InternshipStatus.VALIDATED,
                    InternshipType.PFA, InternshipLocation.COMPANY);
            assertThatCode(() -> validator.assertStudent(actor, internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertStudent_rejectsNullActor() {
            assertThatThrownBy(() -> validator.assertStudent(null, eligibleInternship(1L, 10L)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Actor user is required");
        }

        @Test
        void assertStudent_rejectsNonStudentActor() {
            User actor = user(10L, Role.SUPERVISOR_TEACHER);
            assertThatThrownBy(() -> validator.assertStudent(actor, eligibleInternship(1L, 10L)))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("Only a student can submit progress");
        }

        @Test
        void assertStudent_rejectsNullInternship() {
            User actor = user(10L, Role.STUDENT);
            assertThatThrownBy(() -> validator.assertStudent(actor, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Internship student is required");
        }

        @Test
        void assertStudent_rejectsInternshipWithoutStudent() {
            User actor = user(10L, Role.STUDENT);
            Internship internship = eligibleInternship(1L, 10L);
            internship.setStudent(null);
            assertThatThrownBy(() -> validator.assertStudent(actor, internship))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Internship student is required");
        }

        @Test
        void assertStudent_rejectsDifferentStudent() {
            User actor = user(10L, Role.STUDENT);
            assertThatThrownBy(() -> validator.assertStudent(actor, eligibleInternship(1L, 20L)))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("their own internship");
        }
    }

    @Nested
    class Percentage {

        @Test
        void assertPercentage_acceptsNullAndBounds() {
            for (Integer percentage : Arrays.asList(null, 0, 50, 100)) {
                assertThatCode(() -> validator.assertPercentage(percentage))
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void assertPercentage_rejectsNegativeValue() {
            assertThatThrownBy(() -> validator.assertPercentage(-1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("between 0 and 100");
        }

        @Test
        void assertPercentage_rejectsValueAboveHundred() {
            assertThatThrownBy(() -> validator.assertPercentage(101))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("between 0 and 100");
        }
    }

    @Nested
    class Deliverables {

        @Test
        void assertDeliverables_acceptsSingleValidNewDeliverable() {
            Internship internship = eligibleInternship(1L, 10L);
            List<Deliverable> deliverables = List.of(deliverable(internship, "Report", "https://example.test/report"));
            assertThatCode(() -> validator.assertDeliverables(deliverables, internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertDeliverables_rejectsNullList() {
            assertThatThrownBy(() -> validator.assertDeliverables(null, eligibleInternship(1L, 10L)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("At least one deliverable is required");
        }

        @Test
        void assertDeliverables_rejectsEmptyList() {
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(), eligibleInternship(1L, 10L)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("At least one deliverable is required");
        }

        @Test
        void assertDeliverables_rejectsNullInternship() {
            Deliverable deliverable = deliverable(eligibleInternship(1L, 10L), "Report", "https://example.test/r");
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("persisted internship is required");
        }

        @Test
        void assertDeliverables_rejectsInternshipWithoutId() {
            Internship internship = eligibleInternship(1L, 10L);
            internship.setId(null);
            Deliverable deliverable = deliverable(internship, "Report", "https://example.test/r");
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("persisted internship is required");
        }

        @Test
        void assertDeliverables_rejectsNullElement() {
            Internship internship = eligibleInternship(1L, 10L);
            List<Deliverable> deliverables = new ArrayList<>();
            deliverables.add(null);
            assertThatThrownBy(() -> validator.assertDeliverables(deliverables, internship))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Deliverable must not be null");
        }

        @Test
        void assertDeliverables_rejectsPersistedDeliverable() {
            Internship internship = eligibleInternship(1L, 10L);
            Deliverable deliverable = deliverable(internship, "Report", "https://example.test/r");
            deliverable.setId(5L);
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Only new deliverables");
        }

        @Test
        void assertDeliverables_rejectsDeliverableAlreadyAssociatedWithAttempt() {
            Internship internship = eligibleInternship(1L, 10L);
            Deliverable deliverable = deliverable(internship, "Report", "https://example.test/r");
            deliverable.setProgressSubmission(submission(ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED));
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("already associated with an attempt");
        }

        @Test
        void assertDeliverables_rejectsMissingType() {
            Internship internship = eligibleInternship(1L, 10L);
            Deliverable deliverable = deliverable(internship, "Report", "https://example.test/r");
            deliverable.setType(null);
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("type is required");
        }

        @Test
        void assertDeliverables_rejectsNullOrBlankTitle() {
            Internship internship = eligibleInternship(1L, 10L);
            for (String title : Arrays.asList(null, "", "  ")) {
                Deliverable deliverable = deliverable(internship, title, "https://example.test/r");
                assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageContaining("title is required");
            }
        }

        @Test
        void assertDeliverables_rejectsNullOrBlankUrl() {
            Internship internship = eligibleInternship(1L, 10L);
            for (String url : Arrays.asList(null, "", "  ")) {
                Deliverable deliverable = deliverable(internship, "Report", url);
                assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageContaining("URL is required");
            }
        }

        @Test
        void assertDeliverables_rejectsDeliverableOfAnotherInternship() {
            Internship internship = eligibleInternship(1L, 10L);
            Internship otherInternship = eligibleInternship(2L, 20L);
            Deliverable deliverable = deliverable(otherInternship, "Report", "https://example.test/r");
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("must belong to the internship concerned");
        }

        @Test
        void assertDeliverables_rejectsDeliverableWithoutInternship() {
            Internship internship = eligibleInternship(1L, 10L);
            Deliverable deliverable = new Deliverable(null, DeliverableType.REPORT, "Report", "https://example.test/r");
            assertThatThrownBy(() -> validator.assertDeliverables(List.of(deliverable), internship))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("must belong to the internship concerned");
        }
    }

    @Nested
    class StageOrder {

        @Test
        void assertStageOrder_rejectsNullStage() {
            assertThatThrownBy(() -> validator.assertStageOrder(null, List.of()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Progress stage is required");
        }

        @Test
        void assertStageOrder_acceptsInitialWithoutPreviousSubmissions() {
            assertThatCode(() -> validator.assertStageOrder(ProgressStage.INITIAL, null))
                    .doesNotThrowAnyException();
            assertThatCode(() -> validator.assertStageOrder(ProgressStage.INITIAL, List.of()))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertStageOrder_acceptsMidtermAfterValidatedInitial() {
            List<ProgressSubmission> submissions = List.of(
                    submission(ProgressStage.INITIAL, 1, ProgressStatus.VALIDATED));
            assertThatCode(() -> validator.assertStageOrder(ProgressStage.MIDTERM, submissions))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertStageOrder_rejectsMidtermWithoutInitial() {
            assertThatThrownBy(() -> validator.assertStageOrder(ProgressStage.MIDTERM, List.of()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("MIDTERM requires a VALIDATED INITIAL attempt");
        }

        @Test
        void assertStageOrder_rejectsMidtermWhenLatestInitialIsNotValidated() {
            List<ProgressSubmission> submissions = List.of(
                    submission(ProgressStage.INITIAL, 1, ProgressStatus.VALIDATED),
                    submission(ProgressStage.INITIAL, 2, ProgressStatus.REJECTED));
            assertThatThrownBy(() -> validator.assertStageOrder(ProgressStage.MIDTERM, submissions))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("MIDTERM requires a VALIDATED INITIAL attempt");
        }

        @Test
        void assertStageOrder_acceptsFinalAfterValidatedMidterm() {
            List<ProgressSubmission> submissions = List.of(
                    submission(ProgressStage.MIDTERM, 1, ProgressStatus.VALIDATED));
            assertThatCode(() -> validator.assertStageOrder(ProgressStage.FINAL, submissions))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertStageOrder_rejectsFinalWithoutMidterm() {
            assertThatThrownBy(() -> validator.assertStageOrder(ProgressStage.FINAL, List.of()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("FINAL requires a VALIDATED MIDTERM attempt");
        }

        @Test
        void assertStageOrder_rejectsFinalWhenLatestMidtermIsNotValidated() {
            List<ProgressSubmission> submissions = List.of(
                    submission(ProgressStage.MIDTERM, 1, ProgressStatus.VALIDATED),
                    submission(ProgressStage.MIDTERM, 2, ProgressStatus.SUBMITTED));
            assertThatThrownBy(() -> validator.assertStageOrder(ProgressStage.FINAL, submissions))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("FINAL requires a VALIDATED MIDTERM attempt");
        }

        @Test
        void assertStageOrder_ignoresNullEntriesAndSubmissionsWithoutAttemptNumber() {
            ProgressSubmission withoutAttemptNumber = submission(ProgressStage.INITIAL, 1, ProgressStatus.VALIDATED);
            withoutAttemptNumber.setAttemptNumber(null);
            List<ProgressSubmission> submissions = new ArrayList<>();
            submissions.add(null);
            submissions.add(withoutAttemptNumber);
            submissions.add(submission(ProgressStage.INITIAL, 2, ProgressStatus.VALIDATED));
            assertThatCode(() -> validator.assertStageOrder(ProgressStage.MIDTERM, submissions))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    class NewAttempt {

        @Test
        void assertNewAttemptAllowed_acceptsFirstAndRejectedAttempts() {
            assertThatCode(() -> validator.assertNewAttemptAllowed(null))
                    .doesNotThrowAnyException();
            assertThatCode(() -> validator.assertNewAttemptAllowed(
                    submission(ProgressStage.INITIAL, 1, ProgressStatus.REJECTED)))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertNewAttemptAllowed_rejectsSubmittedValidatedAndPendingAttempts() {
            for (ProgressStatus status : List.of(
                    ProgressStatus.SUBMITTED, ProgressStatus.VALIDATED, ProgressStatus.PENDING)) {
                ProgressSubmission latest = submission(ProgressStage.INITIAL, 1, status);
                assertThatThrownBy(() -> validator.assertNewAttemptAllowed(latest))
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("Only a rejected attempt can be resubmitted");
            }
        }
    }

    @Nested
    class DecisionAuthority {

        @Test
        void assertDecisionAuthority_acceptsAssignedTeacher() {
            User actor = user(30L, Role.SUPERVISOR_TEACHER);
            Internship internship = eligibleInternship(1L, 10L);
            internship.setSupervision(new SupervisionAssignment(
                    internship.getStudent(), teacher(30L), 2026, Instant.now()));
            assertThatCode(() -> validator.assertDecisionAuthority(actor, internship))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertDecisionAuthority_rejectsNullActor() {
            assertThatThrownBy(() -> validator.assertDecisionAuthority(null, eligibleInternship(1L, 10L)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Actor user is required");
        }

        @Test
        void assertDecisionAuthority_rejectsOtherRoles() {
            for (Role role : List.of(Role.STUDENT, Role.PEDAGOGICAL_ADMIN, Role.INDUSTRIAL_SUPERVISOR)) {
                User actor = user(30L, role);
                assertThatThrownBy(() -> validator.assertDecisionAuthority(actor, eligibleInternship(1L, 10L)))
                        .isInstanceOf(SecurityException.class)
                        .hasMessageContaining("Only the academic supervisor can decide");
            }
        }

        @Test
        void assertDecisionAuthority_rejectsInternshipWithoutAssignedTeacher() {
            User actor = user(30L, Role.SUPERVISOR_TEACHER);
            Internship withoutSupervision = eligibleInternship(1L, 10L);
            Internship withNullTeacher = eligibleInternship(2L, 20L);
            withNullTeacher.setSupervision(new SupervisionAssignment(
                    withNullTeacher.getStudent(), null, 2026, Instant.now()));
            for (Internship internship : Arrays.asList(null, withoutSupervision, withNullTeacher)) {
                assertThatThrownBy(() -> validator.assertDecisionAuthority(actor, internship))
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("No academic supervisor is assigned");
            }
        }

        @Test
        void assertDecisionAuthority_rejectsNonAssignedTeacher() {
            User actor = user(30L, Role.SUPERVISOR_TEACHER);
            Internship internship = eligibleInternship(1L, 10L);
            internship.setSupervision(new SupervisionAssignment(
                    internship.getStudent(), teacher(40L), 2026, Instant.now()));
            assertThatThrownBy(() -> validator.assertDecisionAuthority(actor, internship))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("assigned academic supervisor");
        }
    }

    @Nested
    class DecisionAllowed {

        @Test
        void assertDecisionAllowed_acceptsSubmittedAttempt() {
            assertThatCode(() -> validator.assertDecisionAllowed(
                    submission(ProgressStage.INITIAL, 1, ProgressStatus.SUBMITTED)))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertDecisionAllowed_rejectsNullSubmission() {
            assertThatThrownBy(() -> validator.assertDecisionAllowed(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Progress submission is required");
        }

        @Test
        void assertDecisionAllowed_rejectsNonSubmittedAttempts() {
            for (ProgressStatus status : List.of(
                    ProgressStatus.PENDING, ProgressStatus.VALIDATED, ProgressStatus.REJECTED)) {
                ProgressSubmission submission = submission(ProgressStage.INITIAL, 1, status);
                assertThatThrownBy(() -> validator.assertDecisionAllowed(submission))
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("Only a SUBMITTED attempt");
            }
        }
    }

    @Nested
    class RejectionReason {

        @Test
        void assertRejectionReason_acceptsNonBlankReason() {
            assertThatCode(() -> validator.assertRejectionReason("Missing report details"))
                    .doesNotThrowAnyException();
        }

        @Test
        void assertRejectionReason_rejectsNullAndBlankReasons() {
            for (String reason : Arrays.asList(null, "", "  ")) {
                assertThatThrownBy(() -> validator.assertRejectionReason(reason))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageContaining("non-blank rejection reason is required");
            }
        }
    }
}
