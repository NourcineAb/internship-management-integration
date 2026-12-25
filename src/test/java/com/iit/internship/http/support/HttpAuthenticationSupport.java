package com.iit.internship.http.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.Objects;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;

/**
 * MockMvc helpers that keep the real Spring Security filter chain active.
 *
 * <p>The normal entry point is {@link #login(String, String)}, which delegates
 * to Spring Security's {@code formLogin()} request builder. Inspection of that
 * builder in Spring Security 6.4/7 shows that it posts to {@code /login} with
 * {@code username}/{@code password} parameters and a valid CSRF token; this
 * matches {@code SecurityConfig}, which keeps form login, CSRF and sessions.
 *
 * <p>The returned session is a real {@link MockHttpSession} that can be reused
 * on later requests. No {@code addFilters=false}, no {@code @WithMockUser} and
 * no {@code user(...).roles(...)} shortcut is used here.
 *
 * <p>{@link #authenticatedAs(ApplicationUserPrincipal)} is deliberately
 * exceptional: it builds an authenticated token around a real
 * {@link ApplicationUserPrincipal} for narrow filter/authorization checks. It
 * bypasses credential verification and must not replace the login flow in
 * scenarios that exercise password state or password changes.
 */
public final class HttpAuthenticationSupport {

    private static final String LOGIN_URL = "/login";
    private static final String USERNAME_PARAMETER = "username";
    private static final String PASSWORD_PARAMETER = "password";

    private final MockMvc mockMvc;

    public HttpAuthenticationSupport(MockMvc mockMvc) {
        this.mockMvc = Objects.requireNonNull(mockMvc, "mockMvc");
    }

    /** Result of a successful form login, including the reusable session. */
    public record AuthenticatedSession(MockHttpSession session, ApplicationUserPrincipal principal) {
    }

    /** Performs a real form login through MockMvc and captures its session. */
    public AuthenticatedSession login(String email, String rawPassword) throws Exception {
        String username = requireText(email, "email");
        String password = requireText(rawPassword, "rawPassword");
        MvcResult result = mockMvc.perform(formLogin()
                        .loginProcessingUrl(LOGIN_URL)
                        .user(USERNAME_PARAMETER, username)
                        .password(password))
                .andReturn();
        return readAuthenticatedSession(result);
    }

    /**
     * Performs a real form login inside an existing session. Spring Security's
     * {@code formLogin()} builder does not expose a session method, so this
     * overload reproduces its verified POST parameters and CSRF token on the
     * supplied session.
     */
    public AuthenticatedSession login(
            String email, String rawPassword, MockHttpSession existingSession) throws Exception {
        String username = requireText(email, "email");
        String password = requireText(rawPassword, "rawPassword");
        Objects.requireNonNull(existingSession, "existingSession");
        MvcResult result = mockMvc.perform(post(LOGIN_URL)
                        .session(existingSession)
                        .param(USERNAME_PARAMETER, username)
                        .param(PASSWORD_PARAMETER, password)
                        .with(csrf()))
                .andReturn();
        return readAuthenticatedSession(result);
    }

    /** Reads the current principal stored in a reusable session. */
    public ApplicationUserPrincipal principal(MockHttpSession session) {
        Objects.requireNonNull(session, "session");
        return readPrincipal(session);
    }

    /** Authenticated request builder with the session and a valid CSRF token. */
    public MockHttpServletRequestBuilder authenticatedRequest(
            MockHttpSession session, HttpMethod method, String urlTemplate, Object... uriVariables) {
        Objects.requireNonNull(session, "session");
        return request(method, urlTemplate, uriVariables)
                .session(session)
                .with(csrf());
    }

    /** Anonymous request builder: no authenticated session and no credentials. */
    public MockHttpServletRequestBuilder anonymousRequest(
            HttpMethod method, String urlTemplate, Object... uriVariables) {
        return request(method, urlTemplate, uriVariables)
                .with(anonymous());
    }

    /** Executes an authenticated request with CSRF through MockMvc. */
    public ResultActions performAuthenticated(
            MockHttpSession session, HttpMethod method, String urlTemplate, Object... uriVariables)
            throws Exception {
        return mockMvc.perform(authenticatedRequest(session, method, urlTemplate, uriVariables));
    }

    /** Executes an anonymous request through MockMvc. */
    public ResultActions performAnonymous(
            HttpMethod method, String urlTemplate, Object... uriVariables) throws Exception {
        return mockMvc.perform(anonymousRequest(method, urlTemplate, uriVariables));
    }

    /**
     * Exception-only helper: builds an authenticated request post-processor from
     * a real entity. The entity must come from the test database; no fabricated
     * role or user id is introduced.
     */
    public RequestPostProcessor authenticatedAs(User user) {
        Objects.requireNonNull(user, "user");
        return authenticatedAs(new ApplicationUserPrincipal(user));
    }

    /**
     * Exception-only helper: builds an authenticated request post-processor from
     * a real {@link ApplicationUserPrincipal}. It does not perform a login and
     * must not be used for the temporary-password change scenario.
     */
    public RequestPostProcessor authenticatedAs(ApplicationUserPrincipal principal) {
        Objects.requireNonNull(principal, "principal");
        var token = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());
        return authentication(token);
    }

    private AuthenticatedSession readAuthenticatedSession(MvcResult result) {
        HttpSession rawSession = result.getRequest().getSession(false);
        if (!(rawSession instanceof MockHttpSession session)) {
            throw new IllegalStateException(
                    "Login did not create a reusable MockHttpSession; check the login MvcResult status");
        }
        return new AuthenticatedSession(session, readPrincipal(session));
    }

    private ApplicationUserPrincipal readPrincipal(MockHttpSession session) {
        Object attribute = session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        if (!(attribute instanceof SecurityContext context)) {
            throw new IllegalStateException(
                    "No SecurityContext in session; attribute=" + attribute + "; check the login result");
        }
        if (context.getAuthentication() == null) {
            throw new IllegalStateException(
                    "Null authentication in session context; check the login result");
        }
        Object principalObj = context.getAuthentication().getPrincipal();
        if (!(principalObj instanceof ApplicationUserPrincipal principal)) {
            throw new IllegalStateException(
                    "Principal is not ApplicationUserPrincipal: " + principalObj
                            + " (class=" + principalObj.getClass() + "); check the login result");
        }
        return principal;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }
}
