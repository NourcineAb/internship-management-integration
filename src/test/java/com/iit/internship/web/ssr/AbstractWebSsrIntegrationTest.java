package com.iit.internship.web.ssr;

import static com.iit.internship.entity.InternshipLocation.COMPANY;
import static com.iit.internship.entity.InternshipLocation.UNIVERSITY;
import static com.iit.internship.entity.InternshipStatus.IN_PROGRESS;
import static com.iit.internship.entity.InternshipStatus.VALIDATED;
import static com.iit.internship.entity.InternshipType.PFE;
import static com.iit.internship.entity.MeetingMode.VIDEO;
import static com.iit.internship.entity.MeetingStatus.PLANNED;
import static com.iit.internship.entity.ObservationType.OBSERVATION;
import static com.iit.internship.entity.ProgressStage.INITIAL;
import static com.iit.internship.entity.ProgressStatus.SUBMITTED;
import static java.time.Instant.parse;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import com.iit.internship.http.support.HttpFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.repository.StudentRepository;

import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base class for SSR/Thymeleaf integration tests.
 *
 * <p>Extends {@link AbstractHttpIntegrationTest} to inherit the Testcontainers
 * database guard, the real form-login/CSRF helpers, and the identity fixture
 * methods ({@code createAdmin}, {@code createStudent}, {@code createTeacher},
 * {@code createIndustrialSupervisor}, {@code createStudentRequiringChange},
 * {@code email}, {@code studentNumber}, {@code encode}, {@code FIXTURE_PASSWORD}).
 *
 * <p>This class adds the five repositories that the SSR flows need
 * ({@code internshipRepository}, {@code progressSubmissionRepository},
 * {@code meetingRepository}, {@code observationRepository},
 * {@code supervisionAssignmentRepository}) and provides plain-repository seed
 * helpers that mirror {@link com.iit.internship.persistence.support.PersistenceFixtures}
 * for supervision assignments, internships, progress submissions, meetings and observations.
 *
 * <p><b>Lazy-collection note (Spring Boot 4 / Hibernate 7):</b> entities persisted in the
 * current session have their lazy collections marked as "loaded". When a test
 * asserts on such a collection after a separate transaction (e.g. a controller
 * call), use the pattern {@code flush() → entityManager.clear() → refetch}
 * and compare {@code ManyToOne} proxies by their id.
 */
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@Transactional
public abstract class AbstractWebSsrIntegrationTest extends AbstractHttpIntegrationTest {

    @Autowired
    protected InternshipRepository internshipRepository;

    @Autowired
    protected ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    protected MeetingRepository meetingRepository;

    @Autowired
    protected ObservationRepository observationRepository;

    @Autowired
    protected SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected TeacherRepository teacherRepository;

    @Autowired
    protected StudentRepository studentRepository;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected EntityManager entityManager;

    // ------------------------------------------------------------------
    // Seed helpers (plain repository saves, mirroring PersistenceFixtures)
    // ------------------------------------------------------------------

    /**
     * Creates and saves a {@link SupervisionAssignment} for the given student
     * and teacher in the given academic year. The unique constraint is
     * (student, teacher, academicYear). After saving, the assignment must be
     * linked to the internship via {@code internship.setSupervision(sa)} so
     * that {@link InternshipRepository#findBySupervisionTeacherIdOrderByIdAsc}
     * returns it for the teacher dashboard.
     */
    protected SupervisionAssignment supervision(Student student, Teacher teacher, int academicYear) {
        SupervisionAssignment sa = new SupervisionAssignment(student, teacher, academicYear, parse("2026-01-01T00:00:00Z"));
        return supervisionAssignmentRepository.saveAndFlush(sa);
    }

    /**
     * Creates and saves an {@link Internship} with the given parameters.
     * {@code InternshipLocation} is an ENUM ({@code COMPANY}/{@code UNIVERSITY}),
     * not an entity. The internship is created in {@code VALIDATED} status by
     * default so that progress tracking is eligible (see
     * {@link com.iit.internship.validator.ProgressRuleValidator#isEligible}).
     *
     * <p>After saving, link the supervision assignment with
     * {@code internship.setSupervision(sa)} if the teacher must see it.
     */
    protected Internship internship(
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Student student,
            Company company,
            com.iit.internship.entity.InternshipType type,
            com.iit.internship.entity.InternshipLocation location) {

        Internship internship = new Internship(title, startDate, endDate, student, company, type, location);
        internship.setStatus(VALIDATED); // eligible for progress tracking
        return internshipRepository.saveAndFlush(internship);
    }

    /**
     * Convenience overload that also sets an industrial supervisor (required
     * for COMPANY + INITIAL/PERFECTIONNEMENT/PFA/PFE combinations by the
     * service-layer matrix). Not needed for UNIVERSITY locations.
     */
    protected Internship internship(
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Student student,
            Company company,
            com.iit.internship.entity.InternshipType type,
            com.iit.internship.entity.InternshipLocation location,
            com.iit.internship.entity.IndustrialSupervisor industrialSupervisor) {

        Internship internship = new Internship(title, startDate, endDate, student, company, type, location, industrialSupervisor);
        internship.setStatus(VALIDATED);
        return internshipRepository.saveAndFlush(internship);
    }

    /**
     * Creates and saves a {@link ProgressSubmission} for the given internship
     * and student. The status should typically be {@code SUBMITTED} for teacher
     * decision tests, or {@code VALIDATED} for chained stage tests.
     */
    protected ProgressSubmission submission(
            Internship internship,
            com.iit.internship.entity.ProgressStage stage,
            int attemptNumber,
            com.iit.internship.entity.ProgressStatus status,
            User submittedBy) {

        ProgressSubmission submission = new ProgressSubmission(
                internship,
                stage,
                attemptNumber,
                status,
                "Summary " + attemptNumber,
                50,
                LocalDate.of(2026, 3, 1),
                parse("2026-03-01T10:00:00Z"),
                submittedBy);
        return progressSubmissionRepository.saveAndFlush(submission);
    }

    /**
     * Creates and saves a {@link Meeting} for the given internship, organized
     * by the given teacher. The status is {@code PLANNED} by default.
     */
    protected Meeting meeting(
            Internship internship,
            Teacher organizer,
            LocalDateTime scheduledAt,
            int durationMinutes,
            com.iit.internship.entity.MeetingMode mode) {

        Meeting meeting = new Meeting(internship, organizer, scheduledAt, durationMinutes, mode, PLANNED);
        return meetingRepository.saveAndFlush(meeting);
    }

    /**
     * Creates and saves an {@link Observation} for the given internship,
     * authored by the given user.
     */
    protected Observation observation(
            Internship internship,
            User author,
            com.iit.internship.entity.ObservationType type,
            String content) {

        Observation observation = new Observation(internship, author, type, content);
        return observationRepository.saveAndFlush(observation);
    }

    // ------------------------------------------------------------------
    // Test-scoped transaction flush + clear helpers
    // ------------------------------------------------------------------

    /**
     * Flushes the current transaction and clears the persistence context.
     * Use before refetching entities to avoid "collection was already loaded"
     * issues with Spring Boot 4 / Hibernate 7 lazy collections.
     */
    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    /**
     * Re-fetches an internship by id after a {@code flushAndClear()}.
     */
    protected Internship refetchInternship(Long id) {
        return internshipRepository.findById(id).orElseThrow();
    }

    /**
     * Re-fetches a progress submission by id after a {@code flushAndClear()}.
     */
    protected ProgressSubmission refetchSubmission(Long id) {
        return progressSubmissionRepository.findById(id).orElseThrow();
    }

    /**
     * Re-fetches a meeting by id after a {@code flushAndClear()}.
     */
    protected Meeting refetchMeeting(Long id) {
        return meetingRepository.findById(id).orElseThrow();
    }

    /**
     * Creates a complete teacher–student–internship fixture suitable for
     * teacher dashboard, progress decisions, meetings and observations.
     *
     * @return the created internship (student has one internship, teacher is the supervisor)
     */
    protected Internship createTeacherStudentInternshipFixture(
            String purpose, int academicYear, com.iit.internship.entity.InternshipType type,
            com.iit.internship.entity.InternshipLocation location) {

        User teacherUser = createTeacher("teacher-" + purpose);
        User studentUser = createStudent("student-" + purpose);
        Teacher teacher = teacherRepository.findById(teacherUser.getId()).orElseThrow();
        Student student = studentRepository.findById(studentUser.getId()).orElseThrow();

        Company company = null;
        if (location == COMPANY) {
            company = companyRepository.saveAndFlush(
                    HttpFixtures.company("Company " + purpose, "REG-" + purpose, "Algeria"));
        }

        Internship internship = internship(
                "Stage " + purpose,
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 6, 30),
                student,
                company,
                type,
                location);

        SupervisionAssignment sa = supervision(student, teacher, academicYear);
        internship.setSupervision(sa);
        internshipRepository.saveAndFlush(internship);

        // Lazy-collection fix: flush + clear so subsequent controller calls
        // re-attach and see the supervision link correctly.
        flushAndClear();
        return refetchInternship(internship.getId());
    }

    /**
     * Creates a complete student–internship fixture suitable for student
     * progress declaration and observation reading (UNIVERSITY + PFE so that
     * {@link com.iit.internship.validator.ProgressRuleValidator#isEligible} returns true).
     */
    protected Internship createStudentInternshipFixture(String purpose) {
        User studentUser = createStudent("student-" + purpose);
        Student student = studentRepository.findById(studentUser.getId()).orElseThrow();

        // UNIVERSITY + PFE → eligible for progress tracking
        Internship internship = internship(
                "Stage " + purpose,
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 6, 30),
                student,
                null, // no company for UNIVERSITY
                PFE,
                UNIVERSITY);
        internship.setStatus(VALIDATED);
        internshipRepository.saveAndFlush(internship);

        flushAndClear();
        return refetchInternship(internship.getId());
    }

    /**
     * Creates a complete admin fixture: two students, two teachers, and their
     * supervision assignments. Useful for assignment list and creation tests.
     *
     * @return the two created students (index 0 = student A, index 1 = student B)
     */
    protected List<User> createAdminAssignmentFixture(String purpose) {
        User teacherA = createTeacher("teacher-a-" + purpose);
        User teacherB = createTeacher("teacher-b-" + purpose);
        User studentA = createStudent("student-a-" + purpose);
        User studentB = createStudent("student-b-" + purpose);

        Teacher tA = teacherRepository.findById(teacherA.getId()).orElseThrow();
        Teacher tB = teacherRepository.findById(teacherB.getId()).orElseThrow();
        Student sA = studentRepository.findById(studentA.getId()).orElseThrow();
        Student sB = studentRepository.findById(studentB.getId()).orElseThrow();

        supervision(sA, tA, 2026);
        supervision(sB, tB, 2026);

        flushAndClear();
        return List.of(studentA, studentB);
    }
}