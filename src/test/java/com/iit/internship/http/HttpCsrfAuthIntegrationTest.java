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
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.dto.response.CsrfTokenResponse;
import com.iit.internship.dto.response.CurrentUserResponse;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import tools.jackson.databind.json.JsonMapper;

/**
 * CSRF protection: the double-submit pair (readable {@code XSRF-TOKEN} cookie
 * echoed in the {@code X-XSRF-TOKEN} header) stays active on every unsafe
 * method, including permitAll endpoints such as {@code POST /api/auth/login}.
 * No CSRF protection is disabled or bypassed anywhere.
 */
public class HttpCsrfAuthIntegrationTest extends AbstractHttpIntegrationTest {

    // ------------------------------------------------------------------
    // CSRF token issuance
    // ------------------------------------------------------------------

    @Test
    void getCsrfReturnsTokenAndWritableCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf")).andReturn();

        assertThat(result.getResponse().getStatus())
                .as("CSRF bootstrap must be public")
                .isEqualTo(200);
        CsrfTokenResponse body = jsonMapper.readValue(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8), CsrfTokenResponse.class);
        assertThat(body.token()).isNotBlank();
        assertThat(body.headerName()).isEqualTo(CSRF_HEADER);
    }

    @Test
    void csrfCookieIsReadableByClient() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf")).andReturn();

        Cookie cookie = result.getResponse().getCookie(CSRF_COOKIE);
        assertThat(cookie)
                .as("The readable XSRF-TOKEN cookie must be present")
                .isNotNull();
        assertThat(cookie.getValue())
                .as("The cookie value must be non-blank")
                .isNotBlank();
    }

    // ------------------------------------------------------------------
    // REST login: CSRF required even though the endpoint is permitAll
    // ------------------------------------------------------------------

    @Test
    void restLoginWithoutCsrfIsRejected() throws Exception {
        createAdmin("csrf-rest-admin");

        ResultActions result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"csrf-rest-admin@iit.test\",\"password\":\"FixTure-P@ssw0rd\"}"));

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void restLoginWithValidCsrfPairSucceeds() throws Exception {
        User admin = createAdmin("csrf-rest-valid");

        ResultActions result = restLoginWithCsrf(admin.getEmail(), "FixTure-P@ssw0rd");
        MvcResult mvcResult = result.andReturn();

        assertThat(mvcResult.getResponse().getStatus()).isEqualTo(200);
        CurrentUserResponse body = jsonMapper.readValue(
                mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8),
                CurrentUserResponse.class);
        assertThat(body.email()).isEqualTo(admin.getEmail());
        assertThat(body.role()).isEqualTo(Role.PEDAGOGICAL_ADMIN.name());
    }

    // ------------------------------------------------------------------
    // REST logout: CSRF required
    // ------------------------------------------------------------------

    @Test
    void restLogoutWithoutCsrfIsRejected() throws Exception {
        User admin = createAdmin("csrf-rest-logout");

        MvcResult login = restLoginWithCsrf(admin.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        ResultActions result = mockMvc.perform(post("/api/auth/logout")
                .session(session));

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void restLogoutWithValidCsrfPairInvalidatesSession() throws Exception {
        User admin = createAdmin("csrf-rest-logout-valid");

        MvcResult login = restLoginWithCsrf(admin.getEmail(), FIXTURE_PASSWORD).andReturn();
        MockHttpSession session = sessionOf(login);

        String token = fetchCsrfToken();
        mockMvc.perform(post("/api/auth/logout")
                .session(session)
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token))
                .andReturn();

        MvcResult after = mockMvc.perform(get("/api/auth/me")
                .session(session))
                .andReturn();
        assertThat(after.getResponse().getStatus()).isEqualTo(401);
    }

    // ------------------------------------------------------------------
    // SSR form login: CSRF required
    // ------------------------------------------------------------------

    @Test
    void ssrLoginWithoutCsrfIsRejected() throws Exception {
        createAdmin("csrf-ssr-admin");

        ResultActions result = mockMvc.perform(post("/login")
                .param("username", "csrf-ssr-admin@iit.test")
                .param("password", FIXTURE_PASSWORD));

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ResultActions restLoginWithCsrf(String email, String rawPassword) throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf")).andReturn();
        String token = jsonMapper.readValue(csrfResult.getResponse().getContentAsString(StandardCharsets.UTF_8), CsrfTokenResponse.class).token();
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(true);
        ResultActions result = mockMvc.perform(post("/api/auth/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + rawPassword + "\"}")
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token));
        return result;
    }

    private MockHttpSession sessionOf(MvcResult result) {
        Object raw = result.getRequest().getSession(false);
        assertThat(raw).isInstanceOf(MockHttpSession.class);
        return (MockHttpSession) raw;
    }
}

