package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.StudentResponse;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.User;

/**
 * Stateless mapping from Student (+ User) to DTO.
 */
@Component
public class StudentMapper {

    public StudentResponse toResponse(Student student) {
        if (student == null) {
            return null;
        }
        User user = student.getUser();
        return new StudentResponse(
                student.getId(),
                user == null ? null : user.getEmail(),
                user == null ? null : user.getFirstName(),
                user == null ? null : user.getLastName(),
                user != null && user.isEnabled(),
                student.getStudentNumber(),
                student.getProgram(),
                student.getYearOfStudy(),
                student.getPhone());
    }

    public List<StudentResponse> toResponses(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return List.of();
        }
        List<StudentResponse> responses = new ArrayList<>(students.size());
        for (Student student : students) {
            responses.add(toResponse(student));
        }
        return responses;
    }
}
