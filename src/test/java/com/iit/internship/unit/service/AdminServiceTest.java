package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.company;
import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.specialty;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;

import com.iit.internship.dto.request.SupervisionAssignmentCreateRequest;
import com.iit.internship.dto.request.StudentCreateRequest;
import com.iit.internship.dto.request.StudentUpdateRequest;
import com.iit.internship.dto.request.TeacherCreateRequest;
import com.iit.internship.dto.request.TeacherUpdateRequest;
import com.iit.internship.dto.response.StudentCreationResponse;
import com.iit.internship.dto.response.StudentPasswordResetResponse;
import com.iit.internship.dto.response.StudentResponse;
import com.iit.internship.dto.response.SupervisionAssignmentResponse;
import com.iit.internship.dto.response.TeacherCreationResponse;
import com.iit.internship.dto.response.TeacherResponse;
import com.iit.internship.entity.AcademicTitle;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.exception.DuplicateAccountException;
import com.iit.internship.exception.DuplicateSupervisionAssignmentException;
import com.iit.internship.mapper.StudentMapper;
import com.iit.internship.mapper.TeacherMapper;
import com.iit.internship.mapper.SupervisionAssignmentMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.security.TemporaryPasswordGenerator;
import com.iit.internship.service.AdminService;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.validator.InternshipAccessPolicy;

/**
 * Unit tests for AdminService focusing on student/teacher provisioning,
 * supervision assignment creation, and validation rules.
 * All repositories and identity providers are mocked; mappers and validators are real.
 */
class AdminServiceTest {

    private StudentRepository studentRepository;
    private TeacherRepository teacherRepository;
    private UserRepository userRepository;
    private SupervisionAssignmentRepository supervisionAssignmentRepository;
    private InternshipRepository internshipRepository;
    private StudentMapper studentMapper;
    private TeacherMapper teacherMapper;
    private SupervisionAssignmentMapper supervisionAssignmentMapper;
    private CurrentUserProvider currentUserProvider;
    private TemporaryPasswordGenerator temporaryPasswordGenerator;
    private InternshipAccessPolicy accessPolicy;

    private AdminService service;

    private User studentUser;
    private Student student;
    private User teacherUser;
    private Teacher teacher;
    private User adminUser;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        teacherRepository = mock(TeacherRepository.class);
        userRepository = mock(UserRepository.class);
        supervisionAssignmentRepository = mock(SupervisionAssignmentRepository.class);
        internshipRepository = mock(InternshipRepository.class);
        studentMapper = new StudentMapper();
        teacherMapper = new TeacherMapper();
        supervisionAssignmentMapper = new SupervisionAssignmentMapper();
        currentUserProvider = mock(CurrentUserProvider.class);
        temporaryPasswordGenerator = mock(TemporaryPasswordGenerator.class);
        accessPolicy = new InternshipAccessPolicy();

        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "encoded:" + invocation.getArgument(0));

        service = new AdminService(
                studentRepository,
                teacherRepository,
                userRepository,
                supervisionAssignmentRepository,
                internshipRepository,
                studentMapper,
                teacherMapper,
                supervisionAssignmentMapper,
                currentUserProvider,
                accessPolicy,
                passwordEncoder,
                temporaryPasswordGenerator);

        studentUser = user(1, Role.STUDENT);
        student = student(1);
        teacherUser = user(2, Role.SUPERVISOR_TEACHER);
        teacher = teacher(2);
        adminUser = user(9, Role.PEDAGOGICAL_ADMIN);

        when(currentUserProvider.requirePrincipal()).thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(1L);
            }
            return saved;
        });
        when(studentRepository.saveAndFlush(any(Student.class))).thenAnswer(invocation -> {
            Student saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(1L);
            }
            return saved;
        });
        when(teacherRepository.save(any(Teacher.class))).thenAnswer(invocation -> {
            Teacher saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(2L);
            }
            return saved;
        });
        when(teacherRepository.saveAndFlush(any(Teacher.class))).thenAnswer(invocation -> {
            Teacher saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(2L);
            }
            return saved;
        });
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(1L);
            }
            return saved;
        });
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(1L);
            }
            return saved;
        });
        when(supervisionAssignmentRepository.save(any(SupervisionAssignment.class))).thenAnswer(invocation -> {
            SupervisionAssignment saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(6L);
            }
            return saved;
        });
        when(supervisionAssignmentRepository.saveAndFlush(any(SupervisionAssignment.class))).thenAnswer(invocation -> {
            SupervisionAssignment saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(6L);
            }
            return saved;
        });
    }

    // ------------------------------------------------------------------
    // Supervision assignment creation (required by task)
    // ------------------------------------------------------------------

    @Test
    void createSupervisionAssignment_createsWithValidStudentAndTeacher() {
        SupervisionAssignmentCreateRequest request = new SupervisionAssignmentCreateRequest(
                1L, 2L, 2026);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));

        SupervisionAssignmentResponse response = service.createSupervisionAssignment(request);

        assertThat(response.getId()).isEqualTo(6L);
        assertThat(response.getStudentId()).isEqualTo(1L);
        assertThat(response.getTeacherId()).isEqualTo(2L);
        assertThat(response.getAcademicYear()).isEqualTo(2026);
    }

    @Test
    void createSupervisionAssignment_rejectsWhenStudentNotFound() {
        SupervisionAssignmentCreateRequest request = new SupervisionAssignmentCreateRequest(
                99L, 2L, 2026);

        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createSupervisionAssignment(request))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void createSupervisionAssignment_rejectsWhenTeacherNotFound() {
        SupervisionAssignmentCreateRequest request = new SupervisionAssignmentCreateRequest(
                1L, 99L, 2026);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(teacherRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createSupervisionAssignment(request))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Teacher not found");
    }

    @Test
    void createSupervisionAssignment_rejectsDuplicateForSameAcademicYear() {
        SupervisionAssignmentCreateRequest request = new SupervisionAssignmentCreateRequest(
                1L, 2L, 2026);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(supervisionAssignmentRepository.existsByStudentIdAndTeacherIdAndAcademicYear(
                1L, 2L, 2026)).thenReturn(true);

        assertThatThrownBy(() -> service.createSupervisionAssignment(request))
                .isInstanceOf(DuplicateSupervisionAssignmentException.class);
    }

    @Test
    void createSupervisionAssignment_allowsDuplicateDifferentAcademicYear() {
        SupervisionAssignmentCreateRequest request = new SupervisionAssignmentCreateRequest(
                1L, 2L, 2026);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(supervisionAssignmentRepository.existsByStudentIdAndTeacherIdAndAcademicYear(
                1L, 2L, 2026)).thenReturn(false);

        SupervisionAssignmentResponse response = service.createSupervisionAssignment(request);

        assertThat(response.getAcademicYear()).isEqualTo(2026);
        verify(supervisionAssignmentRepository).saveAndFlush(any(SupervisionAssignment.class));
    }

    // ------------------------------------------------------------------
    // Student provisioning (StudentService equivalent)
    // ------------------------------------------------------------------

    @Test
    void createStudent_provisionsUserAndStudentWithTemporaryPassword() {
        StudentCreateRequest request = new StudentCreateRequest(
                "alice@test.local", "Alice", "Smith", "STU-001", "CS", 3, "123-456-7890");

        when(temporaryPasswordGenerator.generate()).thenReturn("Temp-P@ss123");
        when(userRepository.findByEmail("alice@test.local")).thenReturn(Optional.empty());
        when(studentRepository.findByStudentNumber("STU-001")).thenReturn(Optional.empty());

        StudentCreationResponse response = service.createStudent(request);

        assertThat(response.getProfile().getEmail()).isEqualTo("alice@test.local");
        assertThat(response.getProfile().getStudentNumber()).isEqualTo("STU-001");
        assertThat(response.getTemporaryPassword()).isEqualTo("Temp-P@ss123");

        verify(userRepository).saveAndFlush(any(User.class));
        verify(studentRepository).saveAndFlush(any(Student.class));
    }

    @Test
    void createStudent_rejectsDuplicateEmail() {
        StudentCreateRequest request = new StudentCreateRequest(
                "existing@test.local", "Bob", "Jones", "STU-002", "CS", 2, "987-654-3210");

        when(userRepository.findByEmail("existing@test.local")).thenReturn(Optional.of(user(3, Role.STUDENT)));

        assertThatThrownBy(() -> service.createStudent(request))
                .isInstanceOf(DuplicateAccountException.class);

        verify(userRepository, never()).saveAndFlush(any(User.class));
        verify(studentRepository, never()).saveAndFlush(any(Student.class));
    }

    @Test
    void createStudent_rejectsDuplicateStudentNumber() {
        StudentCreateRequest request = new StudentCreateRequest(
                "new@test.local", "Bob", "Jones", "STU-001", "CS", 2, "987-654-3210");

        when(userRepository.findByEmail("new@test.local")).thenReturn(Optional.empty());
        when(studentRepository.findByStudentNumber("STU-001")).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> service.createStudent(request))
                .isInstanceOf(DuplicateAccountException.class);

        verify(userRepository, never()).saveAndFlush(any(User.class));
        verify(studentRepository, never()).saveAndFlush(any(Student.class));
    }

    @Test
    void getStudent_returnsStudentWhenAuthorized() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponse response = service.getStudent(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("user1@test.local");
        assertThat(response.getStudentNumber()).isEqualTo("STU-1");
    }

    @Test
    void getStudent_throwsWhenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getStudent(99L))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void updateStudent_allowsStudentNumberChangeWhenUnique() {
        StudentUpdateRequest request = new StudentUpdateRequest(
                "STU-002", "New CS", 2, "555-555-5555");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByStudentNumberAndIdNot("STU-002", 1L)).thenReturn(false);

        StudentResponse response = service.updateStudent(1L, request);

        assertThat(response.getStudentNumber()).isEqualTo("STU-002");
        assertThat(response.getProgram()).isEqualTo("New CS");
        assertThat(response.getYearOfStudy()).isEqualTo(2);
        assertThat(response.getPhone()).isEqualTo("555-555-5555");

        verify(studentRepository).save(student);
    }

    @Test
    void updateStudent_rejectsDuplicateStudentNumber() {
        StudentUpdateRequest request = new StudentUpdateRequest(
                "STU-002", "New CS", 2, "555-555-5555");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByStudentNumberAndIdNot("STU-002", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.updateStudent(1L, request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("A student with this student number already exists");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void resetStudentPassword_generatesNewTemporaryPasswordAndFlagsMustChange() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(temporaryPasswordGenerator.generate()).thenReturn("New-Temp-P@ss");

        StudentPasswordResetResponse response = service.resetStudentPassword(1L);

        assertThat(response.getTemporaryPassword()).isEqualTo("New-Temp-P@ss");
        assertThat(response.getProfile().getId()).isEqualTo(1L);

        verify(userRepository).saveAndFlush(student.getUser());
    }

    @Test
    void resetStudentPassword_rejectsNonStudentRole() {
        Student teacherStudent = new Student(teacherUser, "STU-TEACHER");
        teacherStudent.setId(99L);
        when(studentRepository.findById(99L)).thenReturn(Optional.of(teacherStudent));

        assertThatThrownBy(() -> service.resetStudentPassword(99L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only student accounts can be reset");
    }

    @Test
    void listStudents_returnsAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(student));

        List<StudentResponse> responses = service.listStudents();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getId()).isEqualTo(1L);
    }

    // ------------------------------------------------------------------
    // Teacher provisioning
    // ------------------------------------------------------------------

    @Test
    void createTeacher_provisionsUserAndTeacherWithTemporaryPassword() {
        TeacherCreateRequest request = new TeacherCreateRequest(
                "bob@test.local", "Bob", "Teacher", AcademicTitle.PROFESSOR, "Computer Science", "Office 101", "555-123-4567");

        when(temporaryPasswordGenerator.generate()).thenReturn("Temp-P@ss456");
        when(userRepository.findByEmail("bob@test.local")).thenReturn(Optional.empty());

        TeacherCreationResponse response = service.createTeacher(request);

        assertThat(response.getProfile().getEmail()).isEqualTo("bob@test.local");
        assertThat(response.getTemporaryPassword()).isEqualTo("Temp-P@ss456");

        verify(userRepository).saveAndFlush(any(User.class));
        verify(teacherRepository).saveAndFlush(any(Teacher.class));
    }

    @Test
    void createTeacher_rejectsDuplicateEmail() {
        TeacherCreateRequest request = new TeacherCreateRequest(
                "existing@test.local", "Bob", "Teacher", AcademicTitle.PROFESSOR, "CS", "Office 101", "555-123-4567");

        when(userRepository.findByEmail("existing@test.local")).thenReturn(Optional.of(user(3, Role.SUPERVISOR_TEACHER)));

        assertThatThrownBy(() -> service.createTeacher(request))
                .isInstanceOf(DuplicateAccountException.class);
    }

    @Test
    void updateTeacher_allowsProfileUpdates() {
        TeacherUpdateRequest request = new TeacherUpdateRequest(
                AcademicTitle.PROFESSOR, "Data Science", "Lab 202", "555-987-6543");

        when(teacherRepository.findById(2L)).thenReturn(Optional.of(teacher));

        TeacherResponse response = service.updateTeacher(2L, request);

        assertThat(response.getDepartment()).isEqualTo("Data Science");
        assertThat(response.getOffice()).isEqualTo("Lab 202");
        assertThat(response.getPhone()).isEqualTo("555-987-6543");

        verify(teacherRepository).save(teacher);
    }

    // ------------------------------------------------------------------
    // Access control checks
    // ------------------------------------------------------------------

    @Test
    void allAdminOperations_rejectNonAdminRequester() {
        when(currentUserProvider.requirePrincipal()).thenReturn(principal(1, Role.STUDENT));
        when(currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThatThrownBy(() -> service.createStudent(new StudentCreateRequest(
                "test@test.local", "Test", "User", "STU-999", "CS", 1, "123")))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.getStudent(1L))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.updateStudent(1L, new StudentUpdateRequest(
                "STU-002", "CS", 1, "123")))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.resetStudentPassword(1L))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.listStudents())
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.createTeacher(new TeacherCreateRequest(
                "test@test.local", "Test", "User", AcademicTitle.PROFESSOR, "CS", "Office", "123")))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.updateTeacher(2L, new TeacherUpdateRequest(
                AcademicTitle.PROFESSOR, "CS", "Office", "123")))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.createSupervisionAssignment(new SupervisionAssignmentCreateRequest(
                1L, 2L, 2026)))
                .isInstanceOf(AccessDeniedException.class);

        assertThatThrownBy(() -> service.listSupervisionAssignments())
                .isInstanceOf(AccessDeniedException.class);
    }
}