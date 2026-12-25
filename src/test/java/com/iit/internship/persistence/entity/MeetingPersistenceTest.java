package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.MeetingMode;
import com.iit.internship.entity.MeetingStatus;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Specialty;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.StudentSpecialtyAssignment;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.SpecialtyRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class MeetingPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private SupervisionAssignmentRepository supervisionAssignmentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void meetingIsPersistedWithAllFields() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("met-teacher", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("met-student", "STU-MET-001", "REG-MET-001");

        Meeting meeting = PersistenceFixtures.meeting(internship, teacher, 45);
        meeting.setLocationOrLink("https://meet.example/room-1");
        meeting.setAgenda("Review progress");

        // when
        Meeting found = meetingRepository.save(meeting);
        meetingRepository.flush();
        found = meetingRepository.findById(found.getId()).orElseThrow();

        // then
        assertThat(found.getInternship().getId()).isEqualTo(internship.getId());
        assertThat(found.getOrganizer().getId()).isEqualTo(teacher.getId());
        assertThat(found.getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 3, 10, 10, 0));
        assertThat(found.getDurationMinutes()).isEqualTo(45);
        assertThat(found.getMode()).isEqualTo(MeetingMode.VIDEO);
        assertThat(found.getStatus()).isEqualTo(MeetingStatus.PLANNED);
        assertThat(found.getLocationOrLink()).isEqualTo("https://meet.example/room-1");
        assertThat(found.getAgenda()).isEqualTo("Review progress");
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void meetingsAreOrderedByScheduledAtDescPerInternship() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("met-teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("met-student2", "STU-MET-002", "REG-MET-002");

        Meeting early = PersistenceFixtures.meeting(internship, teacher, 30);
        early.setScheduledAt(LocalDateTime.of(2026, 2, 1, 9, 0));
        Meeting late = PersistenceFixtures.meeting(internship, teacher, 30);
        late.setScheduledAt(LocalDateTime.of(2026, 4, 1, 9, 0));
        meetingRepository.save(early);
        meetingRepository.save(late);

        // when
        var ordered = meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internship.getId());
        var byOrganizer = meetingRepository.findByOrganizerId(teacher.getId());

        // then
        assertThat(ordered).hasSize(2);
        assertThat(ordered.get(0).getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 4, 1, 9, 0));
        assertThat(byOrganizer).hasSize(2);
    }

    @Test
    void durationMustBePositive() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("met-teacher3", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("met-student3", "STU-MET-003", "REG-MET-003");

        Meeting meeting = PersistenceFixtures.meeting(internship, teacher, 0);

        // when/then - duration_minutes > 0 is a database check constraint
        assertThrows(DataIntegrityViolationException.class, () -> {
            meetingRepository.save(meeting);
            meetingRepository.flush();
        });
    }

    private Internship buildInternship(String studentKey, String studentNumber, String registrationNumber) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(studentKey + "-t", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        supervisionAssignmentRepository.save(PersistenceFixtures.supervision(student, teacher, 2026));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, java.time.LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        return internshipRepository.save(PersistenceFixtures.internship(
                "MET Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
    }
}
