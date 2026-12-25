package com.iit.internship.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.response.AssignedStudentResponse;
import com.iit.internship.service.TeacherService;

/**
 * Endpoints for the authenticated SUPERVISOR_TEACHER.
 */
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * Students assigned to the connected teacher through SupervisionAssignment.
     * The optional academicYear filter is supplied by the caller; the teacher
     * identity is never taken from request parameters.
     */
    @GetMapping("/students")
    public ResponseEntity<List<AssignedStudentResponse>> listAssignedStudents(
            @RequestParam(name = "academicYear", required = false) Integer academicYear) {
        return ResponseEntity.ok(teacherService.listAssignedStudents(academicYear));
    }
}
