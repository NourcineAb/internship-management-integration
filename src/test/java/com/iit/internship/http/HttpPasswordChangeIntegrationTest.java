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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.dto.response.CsrfTokenResponse;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import tools.jackson.databind.json.JsonMapper;

/**
 * Mandatory password change for the account taken from the security context,
 * both through the REST endpoint and the SSR form page.
 */
public class HttpPasswordChangeIntegrationTest extends AbstractHttpIntegrationTest {

    // ------------------------------------------------------------------
    // REST change-password
    // ------------------------------------------------------------------

    @Test
    void restChangeOwnPasswordSucceedsAndClearsFlag() throws Exception {
        User student = createStudent("pwd-rest");
        MockHttpSession session = login(student).session();

        String token = fetchCsrfToken();
        ResultActions result = mockMvc.perform(post("/api/auth/change-password")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(newPasswordPayload(FIXTURE_PASSWORD, "New-FixTure-P@ssw0rd1"))
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token));

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(204);

        MvcResult me = mockMvc.perform(get("/api/auth/me").session(session)).andReturn();
        assertThat(me.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void restChangeOwnPasswordRejectsWrongCurrentPassword() throws Exception {
        User student = createStudent("pwd-wrong");
        MockHttpSession session = login(student).session();

        ResultActions result = changeOwnPassword(session, "wrong-current", "New-FixTure-P@ssw0rd1");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void restChangeOwnPasswordRejectsSameAsCurrent() throws Exception {
        User student = createStudent("pwd-same");
        MockHttpSession session = login(student).session();

        ResultActions result = changeOwnPassword(session, FIXTURE_PASSWORD, FIXTURE_PASSWORD);

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void restChangeOwnPasswordRejectsNewPasswordTooLong() throws Exception {
        User student = createStudent("pwd-long");
        MockHttpSession session = login(student).session();

        String tooLong = "a".repeat(73);
        ResultActions result = changeOwnPassword(session, FIXTURE_PASSWORD, tooLong);

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void restChangeOwnPasswordWithoutSessionIsUnauthorized() throws Exception {
        ResultActions result = changeOwnPassword(null, FIXTURE_PASSWORD, "New-FixTure-P@ssw0rd1");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void restChangeOwnPasswordRejectsMissingField() throws Exception {
        User student = createStudent("pwd-missing");
        MockHttpSession session = login(student).session();

        String token = fetchCsrfToken();
        ResultActions result = mockMvc.perform(post("/api/auth/change-password")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"" + FIXTURE_PASSWORD + "\"}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token));

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void restChangeOwnPasswordThenCanLoginWithNewPassword() throws Exception {
        User student = createStudent("pwd-newlogin");

        MockHttpSession session = login(student).session();
        changeOwnPassword(session, FIXTURE_PASSWORD, "New-FixTure-P@ssw0rd2").andReturn();

        String token = fetchCsrfToken();
        MvcResult logout = mockMvc.perform(post("/api/auth/logout")
                .session(session)
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();
        assertThat(logout.getResponse().getStatus()).isEqualTo(204);

        MvcResult relogin = restLoginWithCsrf(student.getEmail(), "New-FixTure-P@ssw0rd2").andReturn();
        assertThat(relogin.getResponse().getStatus()).isEqualTo(200);
    }

    // ------------------------------------------------------------------
    // SSR password change page
    // ------------------------------------------------------------------

    @Test
    void ssrPasswordFormRendersForAuthenticatedUser() throws Exception {
        User student = createStudent("pwd-ssr");
        MockHttpSession session = login(student).session();

        MvcResult result = mockMvc.perform(get("/app/account/password").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void ssrPasswordChangeSucceedsAndRedirectsToDashboard() throws Exception {
        User student = createStudent("pwd-ssr-change");
        MockHttpSession session = login(student).session();

        String token = fetchCsrfToken();
        MvcResult result = mockMvc.perform(post("/app/account/password")
                .session(session)
                .param("currentPassword", FIXTURE_PASSWORD)
                .param("newPassword", "New-FixTure-P@ssw0rd3")
                .param("confirmPassword", "New-FixTure-P@ssw0rd3")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/csr/student");
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ResultActions changeOwnPassword(MockHttpSession session, String current, String newPassword)
            throws Exception {
        String token = fetchCsrfToken();
        MockHttpServletRequestBuilder builder = post("/api/auth/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newPasswordPayload(current, newPassword))
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token);
        if (session != null) {
            builder.session(session);
        }
        return mockMvc.perform(builder);
    }

    private String newPasswordPayload(String current, String newPassword) {
        return "{\"currentPassword\":\"" + current + "\",\"newPassword\":\"" + newPassword + "\"}";
    }

    private ResultActions restLoginWithCsrf(String email, String rawPassword) throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf")).andReturn();
        String token = jsonMapper.readValue(csrfResult.getResponse().getContentAsString(StandardCharsets.UTF_8), CsrfTokenResponse.class).token();
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(true);
        return mockMvc.perform(post("/api/auth/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + rawPassword + "\"}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token));
    }
}

