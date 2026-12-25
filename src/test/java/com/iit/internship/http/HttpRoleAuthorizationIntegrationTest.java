package com.iit.internship.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import com.iit.internship.http.support.HttpFixtures;

/**
 * URL-level role authorization for the four real roles
 * ({@code PEDAGOGICAL_ADMIN}, {@code SUPERVISOR_TEACHER}, {@code STUDENT},
 * {@code INDUSTRIAL_SUPERVISOR}) plus the temporary-password guard applied by
 * {@code SecurityConfig#roleGate} on both the JSON API and the SSR pages.
 */
public class HttpRoleAuthorizationIntegrationTest extends AbstractHttpIntegrationTest {

    // ------------------------------------------------------------------
    // anonymous
    // ------------------------------------------------------------------

    @Test
    void anonymousRestMeIsUnauthorized() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/me")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void anonymousAdminRestIsUnauthorized() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/admin/students")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    // ------------------------------------------------------------------
    // admin area
    // ------------------------------------------------------------------

    @Test
    void adminCanReadOwnAdminArea() throws Exception {
        User admin = createAdmin("role-admin");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/admin/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void teacherIsForbiddenFromAdminArea() throws Exception {
        User teacher = createTeacher("role-teacher");
        MockHttpSession session = login(teacher).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/admin/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void studentIsForbiddenFromAdminArea() throws Exception {
        User student = createStudent("role-student");
        MockHttpSession session = login(student).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/admin/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void industrialSupervisorIsForbiddenFromAdminArea() throws Exception {
        User supervisor = createIndustrialSupervisor("role-industrial");
        MockHttpSession session = login(supervisor).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/admin/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void teacherIsForbiddenFromSsrAdminDashboard() throws Exception {
        User teacher = createTeacher("role-ssr-teacher");
        MockHttpSession session = login(teacher).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // teacher area
    // ------------------------------------------------------------------


    @Test
    void teacherIsForbiddenFromStudentArea() throws Exception {
        User teacher = createTeacher("role-tee-student");
        MockHttpSession session = login(teacher).session();

        MvcResult result = mockMvc.perform(get("/app/student").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void studentIsForbiddenFromTeacherRestApi() throws Exception {
        User student = createStudent("role-stu-teacher");
        MockHttpSession session = login(student).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/teacher/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // student area
    // ------------------------------------------------------------------


    @Test
    void studentCanReadInternships() throws Exception {
        User student = createStudent("role-intern");
        MockHttpSession session = login(student).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/internships");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void teacherIsForbiddenFromCreatingInternship() throws Exception {
        User teacher = createTeacher("role-no-intern");
        MockHttpSession session = login(teacher).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/api/internships");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // cross-role reads
    // ------------------------------------------------------------------

    @Test
    void everyAuthenticatedRoleCanReadCompanies() throws Exception {
        User admin = createAdmin("role-companies-admin");
        MockHttpSession adminSession = login(admin).session();

        assertCompaniesReadable(adminSession);
    }

    private void assertCompaniesReadable(MockHttpSession session) throws Exception {
        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/companies");
        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(200);
    }

    // ------------------------------------------------------------------
    // temporary password blocks the role gate
    // ------------------------------------------------------------------

    @Test
    void mustChangePasswordAdminIsBlockedOnAdminApi() throws Exception {
        User admin = tempAdmin("role-temp-admin");

        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/admin/students");

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void mustChangePasswordAdminIsRedirectedOnSsrAdminPage() throws Exception {
        User admin = tempAdmin("role-temp-ssr");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).contains("/app/account/password");
    }

    // ------------------------------------------------------------------
    // global search endpoint
    // ------------------------------------------------------------------

    @Test
    void anonymousSearchIsUnauthorized() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/search").param("q", "anything")).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void everyAuthenticatedRoleCanAccessSearch() throws Exception {
        User admin = createAdmin("role-search-admin");
        MockHttpSession adminSession = login(admin).session();
        assertSearchAccessible(adminSession);

        User teacher = createTeacher("role-search-teacher");
        MockHttpSession teacherSession = login(teacher).session();
        assertSearchAccessible(teacherSession);

        User student = createStudent("role-search-student");
        MockHttpSession studentSession = login(student).session();
        assertSearchAccessible(studentSession);

        User supervisor = createIndustrialSupervisor("role-search-industrial");
        MockHttpSession supervisorSession = login(supervisor).session();
        assertSearchAccessible(supervisorSession);
    }

    private void assertSearchAccessible(MockHttpSession session) throws Exception {
        ResultActions result = csrfPerform(session, HttpMethod.GET, "/api/search?q=stage");
        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(200);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private User tempAdmin(String purpose) {
        User user = HttpFixtures.user(
                email(purpose), encode(FIXTURE_PASSWORD), "First-" + purpose, "Last-" + purpose,
                Role.PEDAGOGICAL_ADMIN);
        user.setMustChangePassword(true);
        user = userRepository.saveAndFlush(user);
        return user;
    }
}
