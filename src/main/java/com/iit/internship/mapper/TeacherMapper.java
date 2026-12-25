package com.iit.internship.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.iit.internship.dto.response.TeacherResponse;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;

/**
 * Stateless mapping from Teacher (+ User) to DTO.
 */
@Component
public class TeacherMapper {

    public TeacherResponse toResponse(Teacher teacher) {
        if (teacher == null) {
            return null;
        }
        User user = teacher.getUser();
        return new TeacherResponse(
                teacher.getId(),
                user == null ? null : user.getEmail(),
                user == null ? null : user.getFirstName(),
                user == null ? null : user.getLastName(),
                user != null && user.isEnabled(),
                teacher.getTitle(),
                teacher.getDepartment(),
                teacher.getOffice(),
                teacher.getPhone());
    }

    public List<TeacherResponse> toResponses(List<Teacher> teachers) {
        if (teachers == null || teachers.isEmpty()) {
            return List.of();
        }
        List<TeacherResponse> responses = new ArrayList<>(teachers.size());
        for (Teacher teacher : teachers) {
            responses.add(toResponse(teacher));
        }
        return responses;
    }
}
