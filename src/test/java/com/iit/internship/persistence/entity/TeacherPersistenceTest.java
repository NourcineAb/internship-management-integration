package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.AcademicTitle;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.ProgressStage;
import com.iit.internship.entity.ProgressStatus;
import com.iit.internship.entity.ProgressSubmission;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ProgressSubmissionRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class TeacherPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Test
    void teacherIsPersistedWithUserAndSpecialties() {
        // given
        User user = PersistenceFixtures.user("teacher1", Role.SUPERVISOR_TEACHER);
        userRepository.save(user);

        Specialty specialty1 = PersistenceFixtures.specialty("INFO");
        Specialty specialty2 = PersistenceFixtures.specialty("MATH");
        specialtyRepository.saveAll(List.of(specialty1, specialty2));

        Teacher teacher = PersistenceFixtures.teacher(user, "Computer Science");
        teacher.setTitle(AcademicTitle.PROFESSOR);
        teacher.setOffice("B-305");
        teacher.setPhone("+216 70 000 000");
        teacher.getSpecialties().add(specialty1);
        teacher.getSpecialties().add(specialty2);
        teacherRepository.save(teacher);

        // when
        Teacher found = teacherRepository.findById(teacher.getId()).orElseThrow();

        // then
        assertThat(found.getId()).isNotNull();
        assertThat(found.getUser()).isSameAs(user);
        assertThat(found.getDepartment()).isEqualTo("Computer Science");
        assertThat(found.getTitle()).isEqualTo(AcademicTitle.PROFESSOR);
        assertThat(found.getSpecialties()).hasSize(2);
        assertThat(found.getSpecialties()).extracting(Specialty::getCode)
                .containsExactlyInAnyOrder(specialty1.getCode(), specialty2.getCode());
    }

    @Test
    void teacherHasBidirectionalRelationshipWithSupervisionAndMeetingsAndProgressSubmissions() {
        // given
        User user = userRepository.save(PersistenceFixtures.user("teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(user, "Math"));

        User studentUser = userRepository.save(PersistenceFixtures.user("student5", Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, "STU-005"));
        SupervisionAssignment supervision = supervisionAssignmentRepository.save(
                new SupervisionAssignment(student, teacher, 2026, Instant.parse("2026-01-01T00:00:00Z")));

        Internship internship = new Internship(
                "Internship", LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30),
                student, null, InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
        internship.setSupervision(supervision);
        internship.setStatus(InternshipStatus.DRAFT);
        internship = internshipRepository.save(internship);

        User submittedBy = userRepository.save(PersistenceFixtures.user("student5-sub", Role.STUDENT));
        ProgressSubmission submission = PersistenceFixtures.submission(
                internship, ProgressStage.INITIAL, 1, ProgressStatus.VALIDATED, submittedBy);
        submission.setDecidedBy(teacher);
        submission.setValidatorComment("Approved");
        progressSubmissionRepository.save(submission);

        meetingRepository.save(PersistenceFixtures.meeting(internship, teacher, 30));
        entityManager.flush();
        // The teacher's collections were registered as "loaded" when the teacher
        // was persisted, so they never lazy-load from the database. Clearing the
        // session forces findById to re-read the teacher row and its collections.
        entityManager.clear();

        // when
        Teacher refreshed = teacherRepository.findById(teacher.getId()).orElseThrow();

        // then
        assertThat(refreshed.getSupervisionAssignments()).hasSize(1);
        assertThat(refreshed.getDecidedProgressSubmissions()).hasSize(1);
        assertThat(refreshed.getOrganizedMeetings()).hasSize(1);
        // Lazy ManyToOne references are read back as proxies, so compare ids
        assertThat(refreshed.getSupervisionAssignments().get(0).getStudent().getId()).isEqualTo(student.getId());
        assertThat(refreshed.getDecidedProgressSubmissions().get(0).getInternship().getId()).isEqualTo(internship.getId());
        assertThat(refreshed.getOrganizedMeetings().get(0).getInternship().getId()).isEqualTo(internship.getId());
    }

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private ProgressSubmissionRepository progressSubmissionRepository;

    @Autowired
    private MeetingRepository meetingRepository;
}
