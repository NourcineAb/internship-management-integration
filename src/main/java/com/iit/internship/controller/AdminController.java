package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
import com.iit.internship.service.AdminService;

import jakarta.validation.Valid;

/**
 * Administrative endpoints for pedagogical administration (PEDAGOGICAL_ADMIN only).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> listStudents() {
        return ResponseEntity.ok(adminService.listStudents());
    }

    /** Creates a student account with a one-time generated password. */
    @PostMapping("/students")
    public ResponseEntity<StudentCreationResponse> createStudent(
            @Valid @RequestBody StudentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createStudent(request));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getStudent(id));
    }

    /** Profile fields only; no account or credential data is accepted here. */
    @PutMapping("/students/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id, @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateStudent(id, request));
    }

    /**
     * Resets the student password, generating a new temporary password.
     * Returns the profile and the temporary password for one-time display.
     */
    @PostMapping("/students/{id}/reset-password")
    public ResponseEntity<StudentPasswordResetResponse> resetStudentPassword(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.resetStudentPassword(id));
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherResponse>> listTeachers() {
        return ResponseEntity.ok(adminService.listTeachers());
    }

    /** Creates a teacher account with a one-time generated password. */
    @PostMapping("/teachers")
    public ResponseEntity<TeacherCreationResponse> createTeacher(
            @Valid @RequestBody TeacherCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createTeacher(request));
    }

    @GetMapping("/teachers/{id}")
    public ResponseEntity<TeacherResponse> getTeacher(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getTeacher(id));
    }

    /** Profile fields only; no account or credential data is accepted here. */
    @PutMapping("/teachers/{id}")
    public ResponseEntity<TeacherResponse> updateTeacher(
            @PathVariable Long id, @Valid @RequestBody TeacherUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateTeacher(id, request));
    }

    /**
     * Assign a teacher to a student for an academic year (SupervisionAssignment).
     * Admin only; does not silently replace an existing identical assignment (unique constraint).
     */
    @PostMapping("/supervision-assignments")
    public ResponseEntity<SupervisionAssignmentResponse> createSupervisionAssignment(
            @Valid @RequestBody SupervisionAssignmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createSupervisionAssignment(request));
    }

    @GetMapping("/supervision-assignments")
    public ResponseEntity<List<SupervisionAssignmentResponse>> listSupervisionAssignments() {
        return ResponseEntity.ok(adminService.listSupervisionAssignments());
    }

    @GetMapping("/supervision-assignments/{id}")
    public ResponseEntity<SupervisionAssignmentResponse> getSupervisionAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getSupervisionAssignment(id));
    }

    @GetMapping("/internships/stats")
    public ResponseEntity<InternshipStatsResponse> getInternshipStats() {
        return ResponseEntity.ok(adminService.getInternshipStats());
    }
}
