package com.iit.internship.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.dto.response.CurrentUserResponse;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import com.iit.internship.http.support.HttpAuthenticationSupport;
import tools.jackson.databind.json.JsonMapper;

/**
 * Authentication scenarios for both the SPA (REST) and SSR (form) clients,
 * sharing the same Spring Security session, provider and CSRF protection.
 */
public class HttpAuthenticationIntegrationTest extends AbstractHttpIntegrationTest {

    // ------------------------------------------------------------------
    // SSR form login
    // ------------------------------------------------------------------

    @Test
    void formLoginCreatesSessionAndRedirectsToRoleLanding() throws Exception {
        User admin = createAdmin("auth-form-admin");

        MvcResult result = performFormLogin(admin.getEmail(), FIXTURE_PASSWORD);

        assertThat(result.getResponse().getStatus())
                .as("A successful form login must redirect (302), actual: "
                        + result.getResponse().getStatus())
                .isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/admin");

        HttpAuthenticationSupport.AuthenticatedSession session = login(admin);
        assertThat(session.principal().getEmail()).isEqualTo(admin.getEmail());
        assertThat(session.principal().getRole()).isEqualTo(Role.PEDAGOGICAL_ADMIN);
        assertThat(session.principal().isMustChangePassword()).isFalse();
    }

    @Test
    void formLoginRejectsWrongPassword() throws Exception {
        User user = createAdmin("auth-form-wrong");

        MvcResult result = performFormLogin(user.getEmail(), "wrong-password");

        assertThat(result.getResponse().getStatus())
                .as("A failed form login must redirect to the login page with an error")
                .isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login?error");
    }

    @Test
    void formLoginRejectsLegacyHash() throws Exception {
        User legacy = createStudentWithLegacyHash("auth-legacy");

        MvcResult result = performFormLogin(legacy.getEmail(), FIXTURE_PASSWORD);

        assertThat(result.getResponse().getStatus())
                .as("A legacy-hash account must not be able to log in")
                .isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login?error");
    }

    @Test
    void formLoginRejectsUnknownEmail() throws Exception {
        MvcResult result = performFormLogin("nobody@iit.test", FIXTURE_PASSWORD);

        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/login?error");
    }

    @Test
    void ssrLogoutInvalidatesSession() throws Exception {
        User admin = createAdmin("auth-ssr-logout");
        HttpAuthenticationSupport.AuthenticatedSession session = login(admin);

        ResultActions logout = csrfPerform(session.session(), HttpMethod.POST, "/logout");

        assertThat(logout.andReturn().getResponse().getStatus()).isEqualTo(302);

        MvcResult after = mockMvc.perform(get("/app/admin").session(session.session()))
                .andReturn();
        assertThat(after.getResponse().getStatus()).isEqualTo(302);
        assertThat(after.getResponse().getRedirectedUrl()).contains("/login");
    }

    // ------------------------------------------------------------------
    // REST login / me / logout
    // ------------------------------------------------------------------

    @Test
    void restLoginReturnsCurrentUser() throws Exception {
        User teacher = createTeacher("auth-rest-teacher");

        ResultActions result = restLogin(teacher.getEmail(), FIXTURE_PASSWORD);
        MvcResult mvc = result.andReturn();

        assertThat(mvc.getResponse().getStatus())
                .as("REST login must return 200, actual: " + mvc.getResponse().getStatus())
                .isEqualTo(200);
        CurrentUserResponse body = jsonMapper.readValue(
                mvc.getResponse().getContentAsString(StandardCharsets.UTF_8), CurrentUserResponse.class);
        assertThat(body.email()).isEqualTo(teacher.getEmail());
        assertThat(body.role()).isEqualTo(Role.SUPERVISOR_TEACHER.name());
        assertThat(body.mustChangePassword()).isFalse();

        MockHttpSession session = sessionOf(mvc);
        assertThat(session).isNotNull();
    }

    @Test
    void restLoginRejectsWrongPassword() throws Exception {
        createAdmin("auth-rest-wrong");

        ResultActions result = restLogin("auth-rest-wrong@iit.test", "wrong-password");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void restMeReturnsCurrentUserAfterRestLogin() throws Exception {
        User student = createStudent("auth-rest-me");

        MvcResult login = restLogin(student.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        MvcResult me = mockMvc.perform(get("/api/auth/me").session(session)).andReturn();

        assertThat(me.getResponse().getStatus()).isEqualTo(200);
        CurrentUserResponse body = jsonMapper.readValue(
                me.getResponse().getContentAsString(StandardCharsets.UTF_8), CurrentUserResponse.class);
        assertThat(body.email()).isEqualTo(student.getEmail());
        assertThat(body.role()).isEqualTo(Role.STUDENT.name());
    }

    @Test
    void restMeWithoutSessionIsUnauthorized() throws Exception {
        MvcResult me = mockMvc.perform(get("/api/auth/me")).andReturn();
        assertThat(me.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void restLogoutInvalidatesSession() throws Exception {
        User admin = createAdmin("auth-rest-logout");

        MvcResult login = restLogin(admin.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        mockMvc.perform(withCsrf(post("/api/auth/logout").session(session))).andReturn();

        MvcResult after = mockMvc.perform(get("/api/auth/me").session(session)).andReturn();
        assertThat(after.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void restMeAfterLoginReportsMustChangePassword() throws Exception {
        User student = createStudentRequiringChange("auth-must-change");

        MvcResult login = restLogin(student.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        MvcResult me = mockMvc.perform(get("/api/auth/me").session(session)).andReturn();

        assertThat(me.getResponse().getStatus()).isEqualTo(200);
        CurrentUserResponse body = jsonMapper.readValue(
                me.getResponse().getContentAsString(StandardCharsets.UTF_8), CurrentUserResponse.class);
        assertThat(body.mustChangePassword()).isTrue();
    }

    @Test
    void mustChangePasswordPrincipalIsRefusedByBusinessEndpoint() throws Exception {
        User student = createStudentRequiringChange("auth-business-refused");

        MvcResult login = restLogin(student.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        ResultActions call = csrfPerform(session, HttpMethod.GET, "/api/internships");

        assertThat(call.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ResultActions restLogin(String email, String rawPassword) throws Exception {
        return mockMvc.perform(withCsrf(post("/api/auth/login"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + rawPassword + "\"}"));
    }

    private MockHttpSession sessionOf(MvcResult result) {
        Object raw = result.getRequest().getSession(false);
        assertThat(raw)
                .as("The REST login must create a reusable session; actual status: "
                        + result.getResponse().getStatus())
                .isInstanceOf(MockHttpSession.class);
        return (MockHttpSession) raw;
    }

}
