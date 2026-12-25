package com.iit.internship.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import com.iit.internship.dto.request.StudentCreateRequest;
import com.iit.internship.dto.response.ApiErrorResponse;
import com.iit.internship.dto.response.CsrfTokenResponse;
import com.iit.internship.dto.response.StudentPasswordResetResponse;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import tools.jackson.databind.json.JsonMapper;

/**
 * Student password reset by a pedagogical admin through the REST endpoint
 * ({@code POST /api/admin/students/{id}/reset-password}) and the SSR page
 * ({@code POST /app/admin/students/{id}/reset-password}).
 */
public class HttpAdminStudentPasswordResetIntegrationTest extends AbstractHttpIntegrationTest {

    // ------------------------------------------------------------------
    // REST reset-password
    // ------------------------------------------------------------------

    @Test
    void adminCanResetStudentPasswordAndReceivesTemporaryPassword() throws Exception {
        User admin = createAdmin("reset-admin");
        User student = createStudent("reset-student");

        MockHttpSession adminSession = login(admin).session();

        String token = fetchCsrfToken();
        MvcResult result = mockMvc.perform(post("/api/admin/students/{id}/reset-password", student.getId())
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        StudentPasswordResetResponse body = jsonMapper.readValue(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8),
                StudentPasswordResetResponse.class);
        assertThat(body.getProfile().getEmail()).isEqualTo(student.getEmail());
        assertThat(body.getTemporaryPassword()).isNotBlank();
    }

    @Test
    void teacherCannotResetStudentPassword() throws Exception {
        User teacher = createTeacher("reset-teacher");
        User student = createStudent("reset-student-2");

        MockHttpSession teacherSession = login(teacher).session();

        String token = fetchCsrfToken();
        MvcResult result = mockMvc.perform(post("/api/admin/students/{id}/reset-password", student.getId())
                .session(teacherSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void anonymousCannotResetStudentPassword() throws Exception {
        User student = createStudent("reset-student-3");

        MvcResult result = mockMvc.perform(post("/api/admin/students/{id}/reset-password", student.getId()))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        ApiErrorResponse body = jsonMapper.readValue(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8),
                ApiErrorResponse.class);
        assertThat(body.getStatus()).isEqualTo(403);
        assertThat(body.getMessage()).isEqualTo("Access denied");
    }

    @Test
    void resetPasswordOnUnknownStudentIsNotFound() throws Exception {
        User admin = createAdmin("reset-admin-2");

        MockHttpSession adminSession = login(admin).session();

        String token = fetchCsrfToken();
        MvcResult result = mockMvc.perform(post("/api/admin/students/{id}/reset-password", 999999L)
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(404);
    }

    // ------------------------------------------------------------------
    // SSR reset-password
    // ------------------------------------------------------------------

    @Test
    void ssrAdminResetPasswordRedirectsToConfirmationPage() throws Exception {
        User admin = createAdmin("reset-ssr-admin");
        User student = createStudent("reset-ssr-student");

        MockHttpSession adminSession = login(admin).session();

        String token = fetchCsrfToken();
        MvcResult result = mockMvc.perform(post("/app/admin/students/{id}/reset-password", student.getId())
                .session(adminSession)
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/students/password-reset");
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private StudentCreateRequest studentCreateRequest(String email) {
        StudentCreateRequest request = new StudentCreateRequest();
        request.setEmail(email);
        request.setFirstName("First");
        request.setLastName("Last");
        request.setStudentNumber("STU-" + email.split("@")[0]);
        request.setProgram("CS");
        request.setYearOfStudy(2);
        return request;
    }
}

