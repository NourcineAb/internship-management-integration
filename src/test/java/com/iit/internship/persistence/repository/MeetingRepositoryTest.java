package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Meeting;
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
class MeetingRepositoryTest extends AbstractPersistenceIntegrationTest {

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
    void findByInternshipIdReturnsMeetings() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("metr-teacher", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("metr-student", "STU-METR-001", "REG-METR-001");
        meetingRepository.save(PersistenceFixtures.meeting(internship, teacher, 30));
        meetingRepository.save(PersistenceFixtures.meeting(internship, teacher, 45));

        // when
        var found = meetingRepository.findByInternshipId(internship.getId());

        // then
        assertThat(found).hasSize(2);
    }

    @Test
    void findByInternshipIdOrderByScheduledAtDescReturnsLatestFirst() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("metr-teacher2", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("metr-student2", "STU-METR-002", "REG-METR-002");

        Meeting early = PersistenceFixtures.meeting(internship, teacher, 30);
        early.setScheduledAt(LocalDateTime.of(2026, 1, 15, 9, 0));
        Meeting late = PersistenceFixtures.meeting(internship, teacher, 30);
        late.setScheduledAt(LocalDateTime.of(2026, 5, 20, 9, 0));
        meetingRepository.save(early);
        meetingRepository.save(late);

        // when
        var ordered = meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internship.getId());

        // then
        assertThat(ordered).hasSize(2);
        assertThat(ordered.get(0).getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 5, 20, 9, 0));
        assertThat(ordered.get(1).getScheduledAt()).isEqualTo(LocalDateTime.of(2026, 1, 15, 9, 0));
    }

    @Test
    void findByOrganizerIdReturnsMeetings() {
        // given
        User teacherUser = userRepository.save(PersistenceFixtures.user("metr-teacher3", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        Internship internship = buildInternship("metr-student3", "STU-METR-003", "REG-METR-003");
        meetingRepository.save(PersistenceFixtures.meeting(internship, teacher, 30));

        // when
        var found = meetingRepository.findByOrganizerId(teacher.getId());

        // then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getOrganizer().getId()).isEqualTo(teacher.getId());
    }

    private Internship buildInternship(String studentKey, String studentNumber, String registrationNumber) {
        User studentUser = userRepository.save(PersistenceFixtures.user(studentKey, Role.STUDENT));
        Student student = studentRepository.save(PersistenceFixtures.student(studentUser, studentNumber));
        Company company = companyRepository.save(PersistenceFixtures.company(registrationNumber));
        User teacherUser = userRepository.save(PersistenceFixtures.user(studentKey + "-sup", Role.SUPERVISOR_TEACHER));
        Teacher teacher = teacherRepository.save(PersistenceFixtures.teacher(teacherUser, "CS"));
        supervisionAssignmentRepository.save(PersistenceFixtures.supervision(student, teacher, 2026));
        Specialty specialty = specialtyRepository.save(PersistenceFixtures.specialty("INFO"));
        StudentSpecialtyAssignment assignment = PersistenceFixtures.assignment(
                student, specialty, java.time.LocalDate.of(2026, 9, 1));
        entityManager.persist(assignment);
        entityManager.flush();

        return internshipRepository.save(PersistenceFixtures.internship(
                "METR Internship", student, company, assignment,
                InternshipType.PFE, InternshipLocation.COMPANY, InternshipStatus.IN_PROGRESS));
    }
}
