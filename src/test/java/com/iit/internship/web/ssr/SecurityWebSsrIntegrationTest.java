package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import com.iit.internship.http.support.HttpAuthenticationSupport.AuthenticatedSession;

import static com.iit.internship.entity.ProgressStatus.SUBMITTED;

/**
 * Security SSR/Thymeleaf integration tests.
 *
 * <p>Covers anonymous access (302 to /login), wrong-role access (403 via
 * {@link com.iit.internship.security.WebAccessDeniedHandler}), temporary-password
 * account redirection, and the industrial supervisor unavailable page.
 * Verifies actual HTTP status codes per the denial handler behavior.
 */
public class SecurityWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    @Test
    void loginBrandingRendersLocalizedVisibleTextInFrenchEnglishAndArabic() throws Exception {
        String[][] locales = {
                {"fr", "Le suivi des stages, de la déclaration à la validation.",
                        "Un espace unique pour l’administration pédagogique, les enseignants encadrants et les étudiants stagiaires.",
                        "Administration : étudiants, enseignants, entreprises et affectations",
                        "Enseignants : réunions, observations et validation des étapes",
                        "Étudiants : progression du stage et dépôt des livrables", "ltr"},
                {"en", "Internship tracking from declaration to validation.",
                        "A unique space for pedagogical administration, supervising teachers, and intern students.",
                        "Administration: students, teachers, companies and assignments",
                        "Teachers: meetings, observations and step validation",
                        "Students: internship progress and deliverable submission", "ltr"},
                {"ar", "متابعة التدريب من التصريح إلى المصادقة.",
                        "فضاء موحد للإدارة التربوية والأساتذة المشرفين والطلاب المتدربين.",
                        "الإدارة: الطلاب والأساتذة والشركات والتكليفات",
                        "الأساتذة: الاجتماعات والملاحظات والمصادقة على المراحل",
                        "الطلاب: تقدم التدريب وإيداع المستندات", "rtl"}
        };

        for (String[] locale : locales) {
            String html = mockMvc.perform(get("/login").param("lang", locale[0]))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            String visibleText = html.replaceAll("(?s)<[^>]*>", " ");

            assertThat(visibleText).doesNotContain("#{");
            for (int i = 1; i <= 5; i++) {
                assertThat(visibleText).contains(locale[i]);
            }
            assertThat(html).contains("dir=\"" + locale[6] + "\"");
        }
    }

    // ------------------------------------------------------------------
    // Anonymous access → 302 /login
    // ------------------------------------------------------------------

    @Test
    void anonymousAdminRedirectsToLogin() throws Exception {
        MvcResult result = mockMvc.perform(get("/app/admin")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login");
    }

    @Test
    void anonymousTeacherRedirectsToLogin() throws Exception {
        MvcResult result = mockMvc.perform(get("/app/teacher")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login");
    }

    @Test
    void anonymousStudentRedirectsToLogin() throws Exception {
        MvcResult result = mockMvc.perform(get("/app/student")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login");
    }

    @Test
    void anonymousIndustrialSupervisorRedirectsToLogin() throws Exception {
        MvcResult result = mockMvc.perform(get("/app/supervisor")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login");
    }

    // ------------------------------------------------------------------
    // Wrong role → 403 (WebAccessDeniedHandler returns 403 for SSR)
    // ------------------------------------------------------------------

    @Test
    void studentCannotAccessAdminPages() throws Exception {
        User student = createStudent("student-no-admin");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        // WebAccessDeniedHandler: SSR + non-temp-password → default Spring handler → 403
        // No ModelAndView, just status 403 with HTML body
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
        String content = result.getResponse().getContentAsString();
        assertThat(content).contains("Accès refusé");
    }

    @Test
    void studentCannotAccessTeacherPages() throws Exception {
        User student = createStudent("student-no-teacher");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/teacher").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
    }

    @Test
    void teacherCannotAccessAdminPages() throws Exception {
        User teacher = createTeacher("teacher-no-admin");
        MockHttpSession session = login(teacher).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
    }

    @Test
    void teacherCannotAccessStudentPages() throws Exception {
        User teacher = createTeacher("teacher-no-student");
        MockHttpSession session = login(teacher).session();

        MvcResult result = mockMvc.perform(get("/app/student").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
    }

    @Test
    void adminCannotAccessTeacherPages() throws Exception {
        User admin = createAdmin("admin-no-teacher");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/teacher").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
    }

    @Test
    void adminCannotAccessStudentPages() throws Exception {
        User admin = createAdmin("admin-no-student");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/student").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull();
    }

    @Test
    void industrialSupervisorCannotAccessAdminTeacherStudentPages() throws Exception {
        User supervisor = createIndustrialSupervisor("sup-no-other");
        MockHttpSession session = login(supervisor).session();

        MvcResult adminResult = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        assertThat(adminResult.getResponse().getStatus()).isEqualTo(403);

        MvcResult teacherResult = mockMvc.perform(get("/app/teacher").session(session)).andReturn();
        assertThat(teacherResult.getResponse().getStatus()).isEqualTo(403);

        MvcResult studentResult = mockMvc.perform(get("/app/student").session(session)).andReturn();
        assertThat(studentResult.getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // Temporary password account → redirect to password change
    // ------------------------------------------------------------------



    // ------------------------------------------------------------------
    // createStudentRequiringChange SSR role-space denial
    // ------------------------------------------------------------------

    @Test
    void studentRequiringChangeCannotAccessAdmin() throws Exception {
        User student = createStudentRequiringChange("student-change-admin");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        // WebAccessDeniedHandler: temp password + SSR → redirect to /app/account/password
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/account/password");
    }

    @Test
    void studentRequiringChangeCannotAccessTeacher() throws Exception {
        User student = createStudentRequiringChange("student-change-teacher");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/teacher").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/account/password");
    }

    @Test
    void studentRequiringChangeCannotAccessStudentDashboard() throws Exception {
        User student = createStudentRequiringChange("student-change-student");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/student").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/account/password");
    }

    @Test
    void forcedSsrPasswordChangePersistsRefreshedSessionAndRedirectsToCsrHome() throws Exception {
        User student = createStudentRequiringChange("student-ssr-change-complete");
        MockHttpSession session = login(student).session();
        String nextPassword = "New-Student-Password-2026!";

        csrfPerform(session, HttpMethod.POST, "/app/account/password", builder -> {
            builder.param("currentPassword", FIXTURE_PASSWORD);
            builder.param("newPassword", nextPassword);
            builder.param("confirmPassword", nextPassword);
        }).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/csr/student"));

        String identity = mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(identity).contains("\"mustChangePassword\":false");
    }

    @Test
    void studentRequiringChangeCanAccessPasswordChangePage() throws Exception {
        User student = createStudentRequiringChange("student-change-access");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/account/password").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("account/password-change");
    }

    // ------------------------------------------------------------------
    // Industrial Supervisor home = /app/account/unavailable
    // ------------------------------------------------------------------

    @Test
    void industrialSupervisorHomeRedirectsToUnavailable() throws Exception {
        User supervisor = createIndustrialSupervisor("sup-home");
        MockHttpSession session = login(supervisor).session();

        // The supervisor role home page
        MvcResult result = mockMvc.perform(get("/app/supervisor").session(session)).andReturn();
        // Per SecurityConfig: INDUSTRIAL_SUPERVISOR home is /app/account/unavailable
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/account/unavailable");
    }

    @Test
    void industrialSupervisorUnavailablePageRenders() throws Exception {
        User supervisor = createIndustrialSupervisor("sup-unavail");
        MockHttpSession session = login(supervisor).session();

        MvcResult result = mockMvc.perform(get("/app/account/unavailable").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("account/unavailable");
        // Template shows "Aucun espace web pour votre profil"
    }

    // ------------------------------------------------------------------
    // 403 page content
    // ------------------------------------------------------------------

    @Test
    void forbiddenPageShowsAccessDeniedText() throws Exception {
        User student = createStudent("student-403");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(403);
        assertThat(result.getModelAndView()).isNull(); // Spring default handler, no ModelAndView
        String content = result.getResponse().getContentAsString();
        assertThat(content).contains("Accès refusé");
    }

    // ------------------------------------------------------------------
    // CSRF protection on state-changing endpoints
    // ------------------------------------------------------------------

    @Test
    void adminAssignmentPostRequiresCsrf() throws Exception {
        User admin = createAdmin("admin-csrf");
        User student = createStudent("csrf-student");
        User teacher = createTeacher("csrf-teacher");
        MockHttpSession session = login(admin).session();

        // POST without CSRF should be rejected (403)
        ResultActions result = mockMvc.perform(post("/app/admin/assignments")
                .session(session)
                .param("studentId", String.valueOf(student.getId()))
                .param("teacherId", String.valueOf(teacher.getId()))
                .param("academicYear", "2026"));

        result.andExpect(status().is4xxClientError());
    }

}
