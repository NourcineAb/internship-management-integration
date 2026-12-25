package com.iit.internship.http.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.Cookie;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;
import java.util.function.Consumer;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.iit.internship.dto.response.CsrfTokenResponse;
import com.iit.internship.persistence.support.DisposablePostgresTestConfiguration;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Base class for the HTTP security integration tests.
 *
 * <p>It starts the real application context against a disposable PostgreSQL
 * Testcontainer and asserts, before every test, that no coordinate can target
 * ({@code internship_db}). The security filter chain runs unmodified through
 * MockMvc: form login, sessions, CSRF and the URL role matrix are all the
 * production behaviour.
 *
 * <p>CSRF-protected unsafe methods are exercised with the app's own flow:
 * {@code GET /api/auth/csrf} issues the readable {@code XSRF-TOKEN} cookie and
 * the same value is echoed through the {@code X-XSRF-TOKEN} header, exactly
 * what {@code SpaCsrfTokenRequestHandler} accepts. No CSRF protection is
 * disabled or bypassed anywhere.
 *
 * <p>Tests are transactional: each test method runs in a transaction that is
 * rolled back after completion, ensuring test isolation without manual cleanup.
 */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(DisposablePostgresTestConfiguration.class)
public abstract class AbstractHttpIntegrationTest {

    protected static final String EXPECTED_DATABASE = "internship_test";
    protected static final String FORBIDDEN_DATABASE = "internship_db";

    /** Plain password of every fixture account, encoded with the app's encoder at creation. */
    protected static final String FIXTURE_PASSWORD = "FixTure-P@ssw0rd";

    /** The readable CSRF cookie written by {@code CookieCsrfTokenRepository} and its accepted header. */
    protected static final String CSRF_COOKIE = "XSRF-TOKEN";
    protected static final String CSRF_HEADER = "X-XSRF-TOKEN";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected Environment environment;

    @Autowired
    protected DataSource dataSource;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected StudentRepository studentRepository;

    @Autowired
    protected TeacherRepository teacherRepository;

    @Autowired
    protected IndustrialSupervisorRepository industrialSupervisorRepository;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JsonMapper jsonMapper;

    private HttpAuthenticationSupport authenticationSupport;

    /** Unique suffix so tests may share one context and one database without collisions. */
    private final String uid = UUID.randomUUID().toString().replace("-", "").substring(0, 10);

    @BeforeEach
    void assertIsolatedTestDatabase() throws Exception {
        assertThat(environment.getActiveProfiles()).contains("test");

        String configuredUrl = environment.getProperty("spring.datasource.url", "");
        assertThat(configuredUrl).doesNotContain(FORBIDDEN_DATABASE);
        if (!configuredUrl.isBlank()) {
            assertThat(configuredUrl).contains("/" + EXPECTED_DATABASE);
        }

        try (Connection connection = dataSource.getConnection()) {
            String jdbcUrl = connection.getMetaData().getURL();
            assertThat(jdbcUrl)
                    .doesNotContain(FORBIDDEN_DATABASE)
                    .contains("/" + EXPECTED_DATABASE);

            try (Statement statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("select current_database()")) {
                assertThat(resultSet.next()).isTrue();
                assertThat(resultSet.getString(1)).isEqualTo(EXPECTED_DATABASE);
            }
        }
    }

    /** Reusable form-login and session helpers around the same MockMvc instance. */
    protected HttpAuthenticationSupport authentication() {
        if (authenticationSupport == null) {
            authenticationSupport = new HttpAuthenticationSupport(mockMvc);
        }
        return authenticationSupport;
    }

    // ------------------------------------------------------------------
    // Unique identifiers and persisted fixtures
    // ------------------------------------------------------------------

    protected String email(String purpose) {
        return purpose + "-" + uid + "@iit.test";
    }

    protected String studentNumber(String purpose) {
        return (purpose + uid).toUpperCase();
    }

    protected String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    protected User createAdmin(String purpose) {
        return createUser(purpose, Role.PEDAGOGICAL_ADMIN);
    }

    protected User createUser(String purpose, Role role) {
        User user = HttpFixtures.user(
                email(purpose), encode(FIXTURE_PASSWORD), "First-" + purpose, "Last-" + purpose, role);
        return userRepository.saveAndFlush(user);
    }

    /** Student account with a managed BCrypt credential and its student profile. */
    protected User createStudent(String purpose) {
        User user = HttpFixtures.user(
                email(purpose), encode(FIXTURE_PASSWORD), "First-" + purpose, "Last-" + purpose, Role.STUDENT);
        user = userRepository.saveAndFlush(user);
        studentRepository.saveAndFlush(HttpFixtures.student(user, studentNumber(purpose)));
        return user;
    }

    /** Supervisor teacher account with its teacher profile. */
    protected User createTeacher(String purpose) {
        User user = HttpFixtures.user(
                email(purpose),
                encode(FIXTURE_PASSWORD),
                "First-" + purpose,
                "Last-" + purpose,
                Role.SUPERVISOR_TEACHER);
        user = userRepository.saveAndFlush(user);
        teacherRepository.saveAndFlush(HttpFixtures.teacher(user));
        return user;
    }

    /** Industrial supervisor account, its employer and its profile in one step. */
    protected User createIndustrialSupervisor(String purpose) {
        User user = HttpFixtures.user(
                email(purpose),
                encode(FIXTURE_PASSWORD),
                "First-" + purpose,
                "Last-" + purpose,
                Role.INDUSTRIAL_SUPERVISOR);
        user = userRepository.saveAndFlush(user);
        Company company = companyRepository.saveAndFlush(
                HttpFixtures.company("Company " + purpose, "REG-" + uid, "Algeria"));
        IndustrialSupervisor supervisor =
                HttpFixtures.industrialSupervisor("Supervisor " + purpose, company);
        supervisor.setUser(user);
        industrialSupervisorRepository.saveAndFlush(supervisor);
        return user;
    }

    /** Student whose temporary password has not been changed yet. */
    protected User createStudentRequiringChange(String purpose) {
        User user = HttpFixtures.user(
                email(purpose), encode(FIXTURE_PASSWORD), "First-" + purpose, "Last-" + purpose, Role.STUDENT);
        user.setMustChangePassword(true);
        user = userRepository.saveAndFlush(user);
        studentRepository.saveAndFlush(HttpFixtures.student(user, studentNumber(purpose)));
        return user;
    }

    /** Student whose credential hash is not managed BCrypt; login must be refused. */
    protected User createStudentWithLegacyHash(String purpose) {
        User user = HttpFixtures.user(
                email(purpose),
                "legacy-plaintext-not-bcrypt",
                "First-" + purpose,
                "Last-" + purpose,
                Role.STUDENT);
        user = userRepository.saveAndFlush(user);
        studentRepository.saveAndFlush(HttpFixtures.student(user, studentNumber(purpose)));
        return user;
    }

    // ------------------------------------------------------------------
    // Login: the real SSR form POST /login, with the cookie + header CSRF pair
    // ------------------------------------------------------------------

    /** Issues the CSRF token of the app: {@code GET /api/auth/csrf}. */
    protected String fetchCsrfToken() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf")).andReturn();
        assertThat(result.getResponse().getStatus())
                .as("GET /api/auth/csrf must be public")
                .isEqualTo(200);
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return jsonMapper.readValue(body, CsrfTokenResponse.class).token();
    }

    /** Performs the real form login; the result carries the session and the redirect. */
    protected MvcResult performFormLogin(String email, String rawPassword) throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf")).andReturn();
        String token = jsonMapper.readValue(csrfResult.getResponse().getContentAsString(StandardCharsets.UTF_8), CsrfTokenResponse.class).token();
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(true);
        return mockMvc.perform(post("/login")
            .session(session)
            .param("username", email)
            .param("password", rawPassword)
            .cookie(new Cookie(CSRF_COOKIE, token))
            .header(CSRF_HEADER, token))
            .andReturn();
    }

    /** Successful form login, returning the reusable session and its principal. */
    protected HttpAuthenticationSupport.AuthenticatedSession login(User user) throws Exception {
        MvcResult result = performFormLogin(user.getEmail(), FIXTURE_PASSWORD);
        return sessionOfSuccessfulLogin(result, user.getEmail());
    }

    protected HttpAuthenticationSupport.AuthenticatedSession login(String email, String rawPassword)
            throws Exception {
        MvcResult result = performFormLogin(email, rawPassword);
        return sessionOfSuccessfulLogin(result, email);
    }

    private HttpAuthenticationSupport.AuthenticatedSession sessionOfSuccessfulLogin(
            MvcResult result, String who) {
        Object rawSession = result.getRequest().getSession(false);
        assertThat(rawSession)
                .as("The form login of " + who + " must create a reusable session; actual status: "
                        + result.getResponse().getStatus())
                .isInstanceOf(MockHttpSession.class);
        MockHttpSession session = (MockHttpSession) rawSession;
        return new HttpAuthenticationSupport.AuthenticatedSession(
                session, authentication().principal(session));
    }

    // ------------------------------------------------------------------
    // CSRF-protected requests
    // ------------------------------------------------------------------

    /** Executes an unsafe method with the session and a valid cookie + header CSRF pair. */
    protected ResultActions csrfPerform(
            MockHttpSession session, HttpMethod method, String url, Object... uriVariables)
            throws Exception {
        String token = fetchCsrfToken();
        return mockMvc.perform(request(method, url, uriVariables)
                .session(session)
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token));
    }

    /** {@link #csrfPerform} with a customizer for body or form parameters. */
    protected ResultActions csrfPerform(
            MockHttpSession session, HttpMethod method, String url,
            Consumer<MockHttpServletRequestBuilder> customize)
            throws Exception {
        String token = fetchCsrfToken();
        MockHttpServletRequestBuilder builder = request(method, url)
                .session(session)
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token);
        customize.accept(builder);
        return mockMvc.perform(builder);
    }

    /** Attaches a valid CSRF cookie + header pair to an existing request builder. */
    protected MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder)
            throws Exception {
        String token = fetchCsrfToken();
        return builder
                .cookie(new Cookie(CSRF_COOKIE, token))
                .header(CSRF_HEADER, token);
    }

    /** Executes an unsafe method with the session but without any CSRF token. */
    protected ResultActions noCsrfPerform(
            MockHttpSession session, HttpMethod method, String url, Object... uriVariables)
            throws Exception {
        return mockMvc.perform(request(method, url, uriVariables).session(session));
    }
}
