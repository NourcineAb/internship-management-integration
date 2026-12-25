package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.entity.User;

/**
 * Rendering SSR/Thymeleaf integration tests for the retained Admin SSR pages
 * and the shared error/unavailable pages.
 */
public class RenderingWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    // ------------------------------------------------------------------
    // Flash messages (success / error) rendered via fragments/components.html
    // ------------------------------------------------------------------

    @Test
    void adminAssignmentCreateShowsFlashSuccess() throws Exception {
        User admin = createAdmin("admin-flash-assign");
        User student = createStudent("flash-student");
        User teacher = createTeacher("flash-teacher");
        MockHttpSession session = login(admin).session();

        csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                })
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/assignments"));

        // Follow redirect - flashSuccess should be rendered in the response
        MvcResult redirected = mockMvc.perform(get("/app/admin/assignments").session(session)).andReturn();
        assertThat(redirected.getResponse().getStatus()).isEqualTo(200);
        String content = redirected.getResponse().getContentAsString();
        // fragments/components.html uses flashSuccess variable
        assertThat(content).contains("L'affectation a été enregistrée");
    }

    @Test
    void adminAssignmentDuplicateShowsFlashError() throws Exception {
        User admin = createAdmin("admin-flash-dup");
        User student = createStudent("dup-flash-student");
        User teacher = createTeacher("dup-flash-teacher");
        MockHttpSession session = login(admin).session();

        // First creation
        csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                })
                .andExpect(status().is3xxRedirection());

        // Second creation - should show formError on re-render
        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                });

        result.andExpect(status().isOk());
        MvcResult reRender = result.andReturn();
        String content = reRender.getResponse().getContentAsString();
        // formError is rendered via fragments/components.html flashError
        assertThat(content).contains("formError");
    }

    @Test
    void adminCreateStudentShowsFlashWithTemporaryPassword() throws Exception {
        User admin = createAdmin("admin-flash-student");
        MockHttpSession session = login(admin).session();

        csrfPerform(session, HttpMethod.POST, "/app/admin/students",
                builder -> {
                    builder.param("email", "flashstudent@iit.test");
                    builder.param("firstName", "Flash");
                    builder.param("lastName", "Student");
                    builder.param("studentNumber", "FLASH001");
                    builder.param("program", "Computer Science");
                    builder.param("yearOfStudy", "3");
                    builder.param("phone", "+213123456789");
                })
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/account-created"));

        MvcResult redirected = mockMvc.perform(get("/app/admin/account-created").session(session)).andReturn();
        String content = redirected.getResponse().getContentAsString();
        assertThat(content).contains("temporaryPassword");
        assertThat(content).contains("Flash Student");
        assertThat(content).contains("flashstudent@iit.test");
    }

    // ------------------------------------------------------------------
    // Empty states
    // ------------------------------------------------------------------

    @Test
    void adminAssignmentsStateMatchesRenderedRows() throws Exception {
        User admin = createAdmin("admin-empty-assign");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/assignments").session(session)).andReturn();
        String content = result.getResponse().getContentAsString();
        @SuppressWarnings("unchecked")
        List<?> rows = (List<?>) result.getModelAndView().getModel().get("rows");
        assertThat(rows).isNotNull();
        if (rows.isEmpty()) {
            assertThat(content).contains("Aucune affectation");
            assertThat(content).contains("Utilisez le formulaire pour affecter un enseignant à un étudiant");
        } else {
            assertThat(content).contains("<table class=\"table\"");
            assertThat(content).doesNotContain("Aucune affectation");
        }
        assertThat(content).contains("id=\"assign-new\"");
    }

    @Test
    void industrialSupervisorUnavailableShowsAucunEspaceWeb() throws Exception {
        User supervisor = createIndustrialSupervisor("sup-rendering");
        MockHttpSession session = login(supervisor).session();

        MvcResult result = mockMvc.perform(get("/app/account/unavailable").session(session)).andReturn();
        String content = result.getResponse().getContentAsString();
        assertThat(content).contains("Aucun espace web pour votre profil");
    }

    // ------------------------------------------------------------------
    // 403 page rendering
    // ------------------------------------------------------------------

    @Test
    void forbiddenPageRendersErrorTemplate() throws Exception {
        User student = createStudent("student-403-render");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull(); // WebAccessDeniedHandler returns 403 without ModelAndView
        String content = result.getResponse().getContentAsString();
        assertThat(content).contains("Accès refusé");
    }
}
