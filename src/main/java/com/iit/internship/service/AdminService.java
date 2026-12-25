package com.iit.internship.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.StudentCreateRequest;
import com.iit.internship.dto.request.StudentUpdateRequest;
import com.iit.internship.dto.request.SupervisionAssignmentCreateRequest;
import com.iit.internship.dto.request.TeacherCreateRequest;
import com.iit.internship.dto.request.TeacherUpdateRequest;
import com.iit.internship.dto.response.InternshipStatsResponse;
import com.iit.internship.dto.response.StudentCreationResponse;
import com.iit.internship.dto.response.StudentPasswordResetResponse;
import com.iit.internship.dto.response.StudentResponse;
import com.iit.internship.dto.response.SupervisionAssignmentResponse;
import com.iit.internship.dto.response.TeacherCreationResponse;
import com.iit.internship.dto.response.TeacherResponse;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.exception.DuplicateAccountException;
import com.iit.internship.exception.DuplicateSupervisionAssignmentException;
import com.iit.internship.mapper.StudentMapper;
import com.iit.internship.mapper.SupervisionAssignmentMapper;
import com.iit.internship.mapper.TeacherMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.security.TemporaryPasswordGenerator;
import com.iit.internship.validator.InternshipAccessPolicy;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SupervisionAssignmentRepository supervisionAssignmentRepository;
    private final InternshipRepository internshipRepository;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final SupervisionAssignmentMapper supervisionAssignmentMapper;
    private final CurrentUserProvider currentUserProvider;
    private final InternshipAccessPolicy accessPolicy;
    private final PasswordEncoder passwordEncoder;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;

    public AdminService(
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            UserRepository userRepository,
            SupervisionAssignmentRepository supervisionAssignmentRepository,
            InternshipRepository internshipRepository,
            StudentMapper studentMapper,
            TeacherMapper teacherMapper,
            SupervisionAssignmentMapper supervisionAssignmentMapper,
            CurrentUserProvider currentUserProvider,
            InternshipAccessPolicy accessPolicy,
            PasswordEncoder passwordEncoder,
            TemporaryPasswordGenerator temporaryPasswordGenerator) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.supervisionAssignmentRepository = supervisionAssignmentRepository;
        this.internshipRepository = internshipRepository;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.supervisionAssignmentMapper = supervisionAssignmentMapper;
        this.currentUserProvider = currentUserProvider;
        this.accessPolicy = accessPolicy;
        this.passwordEncoder = passwordEncoder;
        this.temporaryPasswordGenerator = temporaryPasswordGenerator;
    }

    public List<StudentResponse> listStudents() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        return studentMapper.toResponses(studentRepository.findAll());
    }

    /**
     * Provisions the User and the Student profile in one transaction. The role
     * is derived from the endpoint, never from the payload, and the generated
     * password is encoded before the User is persisted.
     */
    @Transactional
    public StudentCreationResponse createStudent(StudentCreateRequest request) {
        currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN);
        if (userRepository.findByEmail(request.getEmail()).isPresent()
                || studentRepository.findByStudentNumber(request.getStudentNumber()).isPresent()) {
            throw new DuplicateAccountException();
        }

        String temporaryPassword = temporaryPasswordGenerator.generate();
        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(temporaryPassword),
                request.getFirstName(),
                request.getLastName(),
                Role.STUDENT);
        user.setMustChangePassword(true);

        Student student = new Student(user, request.getStudentNumber());
        student.setProgram(request.getProgram());
        student.setYearOfStudy(request.getYearOfStudy());
        student.setPhone(request.getPhone());

        Student saved;
        try {
            userRepository.saveAndFlush(user);
            saved = studentRepository.saveAndFlush(student);
        } catch (DataIntegrityViolationException exception) {
            // A concurrent creation won the unique race; no SQL detail is exposed.
            throw new DuplicateAccountException();
        }
        return new StudentCreationResponse(studentMapper.toResponse(saved), temporaryPassword);
    }

    public StudentResponse getStudent(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));
        return studentMapper.toResponse(student);
    }

    public List<TeacherResponse> listTeachers() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        return teacherMapper.toResponses(teacherRepository.findAll());
    }

    /**
     * Provisions the User and the Teacher profile in one transaction. The role
     * is derived from the endpoint, never from the payload, and the generated
     * password is encoded before the User is persisted.
     */
    @Transactional
    public TeacherCreationResponse createTeacher(TeacherCreateRequest request) {
        currentUserProvider.requireRole(Role.PEDAGOGICAL_ADMIN);
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateAccountException();
        }

        String temporaryPassword = temporaryPasswordGenerator.generate();
        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(temporaryPassword),
                request.getFirstName(),
                request.getLastName(),
                Role.SUPERVISOR_TEACHER);
        user.setMustChangePassword(true);

        Teacher teacher = new Teacher(user);
        teacher.setTitle(request.getTitle());
        teacher.setDepartment(request.getDepartment());
        teacher.setOffice(request.getOffice());
        teacher.setPhone(request.getPhone());

        Teacher saved;
        try {
            userRepository.saveAndFlush(user);
            saved = teacherRepository.saveAndFlush(teacher);
        } catch (DataIntegrityViolationException exception) {
            // A concurrent creation won the unique race; no SQL detail is exposed.
            throw new DuplicateAccountException();
        }
        return new TeacherCreationResponse(teacherMapper.toResponse(saved), temporaryPassword);
    }

    public TeacherResponse getTeacher(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Teacher not found: " + id));
        return teacherMapper.toResponse(teacher);
    }

    /**
     * Resets the password of an existing student account. Generates a new temporary
     * password, updates the user credentials, and forces a password change on next login.
     * The student profile, role, status, and all historical data are preserved.
     */
    @Transactional
    public StudentPasswordResetResponse resetStudentPassword(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));

        User user = student.getUser();
        if (user.getRole() != Role.STUDENT) {
            throw new IllegalStateException("Only student accounts can be reset via this endpoint");
        }

        String temporaryPassword = temporaryPasswordGenerator.generate();
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setMustChangePassword(true);
        userRepository.saveAndFlush(user);

        return new StudentPasswordResetResponse(studentMapper.toResponse(student), temporaryPassword);
    }

    /**
     * Updates student profile fields only. The User account, its credentials and
     * all historical relations are left untouched.
     */
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));

        if (studentRepository.existsByStudentNumberAndIdNot(request.getStudentNumber(), id)) {
            throw new IllegalStateException("A student with this student number already exists");
        }
        student.setStudentNumber(request.getStudentNumber());
        student.setProgram(request.getProgram());
        student.setYearOfStudy(request.getYearOfStudy());
        student.setPhone(request.getPhone());
        return studentMapper.toResponse(studentRepository.save(student));
    }

    /**
     * Updates teacher profile fields only. The User account, its credentials and
     * all historical relations are left untouched.
     */
    @Transactional
    public TeacherResponse updateTeacher(Long id, TeacherUpdateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Teacher not found: " + id));

        teacher.setTitle(request.getTitle());
        teacher.setDepartment(request.getDepartment());
        teacher.setOffice(request.getOffice());
        teacher.setPhone(request.getPhone());
        return teacherMapper.toResponse(teacherRepository.save(teacher));
    }

    public List<SupervisionAssignmentResponse> listSupervisionAssignments() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        return supervisionAssignmentMapper.toResponses(supervisionAssignmentRepository.findAll());
    }

    public SupervisionAssignmentResponse getSupervisionAssignment(Long id) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);
        SupervisionAssignment assignment = supervisionAssignmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Supervision assignment not found: " + id));
        return supervisionAssignmentMapper.toResponse(assignment);
    }

    @Transactional
    public SupervisionAssignmentResponse createSupervisionAssignment(SupervisionAssignmentCreateRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + request.getStudentId()));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new NoSuchElementException("Teacher not found: " + request.getTeacherId()));

        // Pre-check gives a deterministic business conflict; the database unique
        // constraint remains the final guard against concurrent duplicates.
        if (supervisionAssignmentRepository.existsByStudentIdAndTeacherIdAndAcademicYear(
                request.getStudentId(), request.getTeacherId(), request.getAcademicYear())) {
            throw new DuplicateSupervisionAssignmentException();
        }

        SupervisionAssignment assignment = new SupervisionAssignment(
                student,
                teacher,
                request.getAcademicYear(),
                Instant.now());
        SupervisionAssignment saved;
        try {
            saved = supervisionAssignmentRepository.saveAndFlush(assignment);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateSupervisionAssignmentException();
        }
        return supervisionAssignmentMapper.toResponse(saved);
    }

    public InternshipStatsResponse getInternshipStats() {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        accessPolicy.assertAdminDecision(principal);

        List<Internship> all = internshipRepository.findAll();
        long total = all.size();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (InternshipStatus s : InternshipStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        Map<String, Long> byType = new LinkedHashMap<>();
        for (InternshipType t : InternshipType.values()) {
            byType.put(t.name(), 0L);
        }
        for (Internship i : all) {
            if (i.getStatus() != null) {
                byStatus.put(i.getStatus().name(), byStatus.getOrDefault(i.getStatus().name(), 0L) + 1);
            }
            if (i.getType() != null) {
                byType.put(i.getType().name(), byType.getOrDefault(i.getType().name(), 0L) + 1);
            }
        }
        return new InternshipStatsResponse(total, byStatus, byType);
    }
}
