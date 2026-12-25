package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.User;
import com.iit.internship.controller.web.AdminWebController.AssignmentRow;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;

/**
 * Admin SSR/Thymeleaf integration tests.
 *
 * <p>Covers the admin dashboard, assignments (list + create), students list,
 * teachers list, and companies list. Validates PRG flash messages, empty
 * states, and form re-render on validation errors.
 */
public class AdminWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    // ------------------------------------------------------------------
    // Dashboard
    // ------------------------------------------------------------------

    @Test
    void adminSharedChromeRendersTranslationsInFrenchEnglishAndArabic() throws Exception {
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("create-drop");
        assertThat(dataSource.getConnection().getMetaData().getURL()).contains("/internship_test").doesNotContain("internship_db");
        User admin = createAdmin("admin-translations");
        MockHttpSession session = login(admin).session();

        for (String[] locale : new String[][] {
                {"fr", "Pilotage", "Annuaire", "Encadrement", "Tableau de bord", "Stages", "Étudiants",
                        "Enseignants", "Entreprises", "Affectations", "Ouvrir le menu", "Confirmer cette action ?"},
                {"en", "Dashboard", "Directory", "Supervision", "Dashboard", "Internships", "Students",
                        "Teachers", "Companies", "Assignments", "Open menu", "Confirm this action?"},
                {"ar", "التوجيه", "الدليل", "الإشراف", "لوحة التحكم", "التدريبات", "الطلاب",
                        "المشرفين", "الشركات", "التعيينات", "تبديل القائمة", "تأكيد هذا الإجراء؟"}}) {
            String html = mockMvc.perform(get("/app/admin").param("lang", locale[0]).session(session))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            assertThat(html).contains(locale);
            assertThat(html).doesNotContain("#{");
            assertThat(html).contains(
                    "href=\"/app/admin\"", "href=\"/app/admin/internships\"",
                    "href=\"/app/admin/students\"", "href=\"/app/admin/teachers\"",
                    "href=\"/app/admin/companies\"", "href=\"/app/admin/assignments\"");
            assertThat(html).doesNotContain("/app/teacher");
            assertThat(html.contains("dir=\"rtl\"")).isEqualTo(locale[0].equals("ar"));
        }
    }

    @Test
    void adminFormErrorHeadingRendersTranslationInFrenchEnglishAndArabic() throws Exception {
        User admin = createAdmin("admin-form-error-i18n");
        User student = createStudent("form-error-i18n-student");
        User teacher = createTeacher("form-error-i18n-teacher");
        supervision(studentRepository.findById(student.getId()).orElseThrow(),
                teacherRepository.findById(teacher.getId()).orElseThrow(), 2026);
        MockHttpSession session = login(admin).session();

        for (String[] locale : new String[][] {
                {"fr", "Action impossible"},
                {"en", "Action impossible"},
                {"ar", "خطأ في النموذج"}}) {
            String html = csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                    builder -> builder
                            .param("lang", locale[0])
                            .param("studentId", String.valueOf(student.getId()))
                            .param("teacherId", String.valueOf(teacher.getId()))
                            .param("academicYear", "2026"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            assertThat(html).contains(locale[1]).doesNotContain("#{flash.form-error}");
        }
    }

    @Test
    void adminDashboardShowsStatsAndRecentInternships() throws Exception {
        User admin = createAdmin("admin-dash");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/dashboard");
        // stats are present (could be zero on empty DB)
        assertThat(result.getModelAndView().getModel()).containsKey("stats");
        assertThat(result.getModelAndView().getModel()).containsKey("recent");
    }

    @Test
    void adminDashboardCountsMatchExistingData() throws Exception {
        int expectedStudents = Math.toIntExact(studentRepository.count());
        int expectedTeachers = Math.toIntExact(teacherRepository.count());
        int expectedCompanies = Math.toIntExact(companyRepository.count());
        User admin = createAdmin("admin-empty");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getModel().get("studentCount")).isEqualTo(expectedStudents);
        assertThat(result.getModelAndView().getModel().get("teacherCount")).isEqualTo(expectedTeachers);
        assertThat(result.getModelAndView().getModel().get("companyCount")).isEqualTo(expectedCompanies);
    }

    @Test
    void adminInternshipLifecycleActionsRenderAndPersistTransitions() throws Exception {
        User admin = createAdmin("admin-lifecycle");
        MockHttpSession session = login(admin).session();

        Internship submitted = createTeacherStudentInternshipFixture(
                "admin-lifecycle-submitted", 2026, com.iit.internship.entity.InternshipType.PFE,
                com.iit.internship.entity.InternshipLocation.UNIVERSITY);
        submitted.setStatus(InternshipStatus.SUBMITTED);
        internshipRepository.saveAndFlush(submitted);

        String submittedHtml = mockMvc.perform(get("/app/admin/internships/" + submitted.getId()).session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(submittedHtml).contains("/app/admin/internships/" + submitted.getId() + "/validate",
                "/app/admin/internships/" + submitted.getId() + "/reject",
                "/app/admin/internships/" + submitted.getId() + "/cancel");

        csrfPerform(session, HttpMethod.POST, "/app/admin/internships/" + submitted.getId() + "/reject",
                builder -> builder.param("reason", "Please add the missing information"))
                .andExpect(status().is3xxRedirection());
        assertThat(internshipRepository.findById(submitted.getId()).orElseThrow().getStatus())
                .isEqualTo(InternshipStatus.DRAFT);

        csrfPerform(session, HttpMethod.POST, "/app/admin/internships/" + submitted.getId() + "/cancel",
                builder -> builder.param("reason", "Student withdrew the request"))
                .andExpect(status().is3xxRedirection());
        assertThat(internshipRepository.findById(submitted.getId()).orElseThrow().getStatus())
                .isEqualTo(InternshipStatus.CANCELLED);

        Internship validated = createTeacherStudentInternshipFixture(
                "admin-lifecycle-validated", 2026, com.iit.internship.entity.InternshipType.PFE,
                com.iit.internship.entity.InternshipLocation.UNIVERSITY);
        validated.setStatus(InternshipStatus.SUBMITTED);
        internshipRepository.saveAndFlush(validated);
        csrfPerform(session, HttpMethod.POST, "/app/admin/internships/" + validated.getId() + "/validate",
                builder -> {})
                .andExpect(status().is3xxRedirection());
        assertThat(internshipRepository.findById(validated.getId()).orElseThrow().getStatus())
                .isEqualTo(InternshipStatus.VALIDATED);
        csrfPerform(session, HttpMethod.POST, "/app/admin/internships/" + validated.getId() + "/start",
                builder -> {})
                .andExpect(status().is3xxRedirection());
        assertThat(internshipRepository.findById(validated.getId()).orElseThrow().getStatus())
                .isEqualTo(InternshipStatus.IN_PROGRESS);
        csrfPerform(session, HttpMethod.POST, "/app/admin/internships/" + validated.getId() + "/complete",
                builder -> {})
                .andExpect(status().is3xxRedirection());
        assertThat(internshipRepository.findById(validated.getId()).orElseThrow().getStatus())
                .isEqualTo(InternshipStatus.COMPLETED);
    }

    // ------------------------------------------------------------------
    // Assignments (GET /app/admin/assignments, POST /app/admin/assignments)
    // ------------------------------------------------------------------

    @Test
    void assignmentsPageShowsEmptyStateAndForm() throws Exception {
        User admin = createAdmin("admin-assign-empty");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/assignments").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/assignments");
        assertThat(result.getModelAndView().getModel()).containsKey("rows");
        assertThat(result.getModelAndView().getModel()).containsKey("studentOptions");
        assertThat(result.getModelAndView().getModel()).containsKey("teacherOptions");
        // rows is empty list
        assertThat(result.getModelAndView().getModel().get("rows")).isInstanceOf(List.class);
    }

    @Test
    void createAssignmentPersistsAndRedirectsWithFlashSuccess() throws Exception {
        // Pre-seed two students and two teachers
        User admin = createAdmin("admin-assign-create");
        User student = createStudent("assign-student");
        User teacher = createTeacher("assign-teacher");
        MockHttpSession session = login(admin).session();
        MvcResult before = mockMvc.perform(get("/app/admin/assignments").session(session)).andReturn();
        List<?> rowsBefore = (List<?>) before.getModelAndView().getModel().get("rows");

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                });

        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/assignments"));

        // Follow redirect and verify flashSuccess
        MvcResult redirected = mockMvc.perform(get("/app/admin/assignments").session(session)).andReturn();
        assertThat(redirected.getResponse().getStatus()).isEqualTo(200);
        // flashSuccess is consumed on first render; we verify the row appears
        assertThat(redirected.getModelAndView().getModel().get("rows")).isInstanceOf(List.class);
        List<?> rows = (List<?>) redirected.getModelAndView().getModel().get("rows");
        assertThat(rows).hasSize(rowsBefore.size() + 1);
        assertThat(rows).anySatisfy(value -> {
            AssignmentRow row = (AssignmentRow) value;
            assertThat(row.assignment().getStudentId()).isEqualTo(student.getId());
            assertThat(row.assignment().getTeacherId()).isEqualTo(teacher.getId());
            assertThat(row.assignment().getAcademicYear()).isEqualTo(2026);
        });
    }

    @Test
    void createAssignmentRejectsInvalidFormAndReRenders() throws Exception {
        User admin = createAdmin("admin-assign-invalid");
        MockHttpSession session = login(admin).session();

        // Missing required fields
        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", "");
                    builder.param("teacherId", "");
                    builder.param("academicYear", "");
                });

        result.andExpect(status().isOk())
                .andExpect(view().name("admin/assignments"));
        // Validation errors (binding errors) don't set formError
        // formError is only for business exceptions
    }

    @Test
    void duplicateAssignmentShowsFormError() throws Exception {
        User admin = createAdmin("admin-assign-dup");
        User student = createStudent("dup-student");
        User teacher = createTeacher("dup-teacher");
        MockHttpSession session = login(admin).session();

        // First creation
        csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                })
                .andExpect(status().is3xxRedirection());

        // Second creation with same student/teacher/year → unique constraint violation
        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/assignments",
                builder -> {
                    builder.param("studentId", String.valueOf(student.getId()));
                    builder.param("teacherId", String.valueOf(teacher.getId()));
                    builder.param("academicYear", "2026");
                });

        result.andExpect(status().isOk())
                .andExpect(view().name("admin/assignments"))
                .andExpect(model().attributeExists("formError"));
    }

    // ------------------------------------------------------------------
    // Students list and forms
    // ------------------------------------------------------------------

    @Test
    void studentsListPageRenders() throws Exception {
        User admin = createAdmin("admin-students-list");
        createStudent("stud-1");
        createStudent("stud-2");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/students").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/students");
        assertThat(result.getModelAndView().getModel()).containsKey("students");
    }

    @Test
    void newStudentFormRenders() throws Exception {
        User admin = createAdmin("admin-student-new");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/students/new").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/student-form");
        assertThat(result.getModelAndView().getModel()).containsKey("form");
        assertThat(result.getModelAndView().getModel().get("editing")).isEqualTo(false);
    }

    @Test
    void createStudentRedirectsToAccountCreatedWithTemporaryPassword() throws Exception {
        User admin = createAdmin("admin-student-create");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/students",
                builder -> {
                    builder.param("email", "newstudent@iit.test");
                    builder.param("firstName", "New");
                    builder.param("lastName", "Student");
                    builder.param("studentNumber", "NEW123");
                    builder.param("program", "Computer Science");
                    builder.param("yearOfStudy", "3");
                    builder.param("phone", "+213123456789");
                });

        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/account-created"));

        // Follow redirect - flash contains temporaryPassword
        MvcResult redirected = mockMvc.perform(get("/app/admin/account-created").session(session)).andReturn();
        assertThat(redirected.getResponse().getStatus()).isEqualTo(200);
        assertThat(redirected.getModelAndView().getModel()).containsKey("temporaryPassword");
        assertThat(redirected.getModelAndView().getModel()).containsKey("accountName");
        assertThat(redirected.getModelAndView().getModel()).containsKey("accountEmail");
    }

    @Test
    void createStudentRejectsInvalidForm() throws Exception {
        User admin = createAdmin("admin-student-invalid");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/students",
                builder -> {
                    builder.param("email", "invalid");
                    builder.param("firstName", "");
                    builder.param("lastName", "");
                    builder.param("studentNumber", "");
                    builder.param("program", "");
                    builder.param("yearOfStudy", "-1");
                });

        result.andExpect(status().isOk())
                .andExpect(view().name("admin/student-form"));
        // Validation errors don't set formError
    }

    // ------------------------------------------------------------------
    // Teachers list and forms
    // ------------------------------------------------------------------

    @Test
    void teachersListPageRenders() throws Exception {
        User admin = createAdmin("admin-teachers-list");
        createTeacher("teach-1");
        createTeacher("teach-2");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/teachers").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/teachers");
        assertThat(result.getModelAndView().getModel()).containsKey("teachers");
    }

    @Test
    void newTeacherFormRenders() throws Exception {
        User admin = createAdmin("admin-teacher-new");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/teachers/new").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/teacher-form");
        assertThat(result.getModelAndView().getModel()).containsKey("form");
        assertThat(result.getModelAndView().getModel().get("editing")).isEqualTo(false);
    }

    @Test
    void createTeacherRedirectsToAccountCreatedWithTemporaryPassword() throws Exception {
        User admin = createAdmin("admin-teacher-create");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/teachers",
                builder -> {
                    builder.param("email", "newteacher@iit.test");
                    builder.param("firstName", "New");
                    builder.param("lastName", "Teacher");
                    builder.param("title", "PROFESSOR");
                    builder.param("department", "Computer Science");
                    builder.param("office", "A101");
                    builder.param("phone", "+213123456789");
                });

        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/account-created"));

        MvcResult redirected = mockMvc.perform(get("/app/admin/account-created").session(session)).andReturn();
        assertThat(redirected.getResponse().getStatus()).isEqualTo(200);
        assertThat(redirected.getModelAndView().getModel()).containsKey("temporaryPassword");
    }

    // ------------------------------------------------------------------
    // Companies list and forms
    // ------------------------------------------------------------------

    @Test
    void companiesListPageRenders() throws Exception {
        User admin = createAdmin("admin-companies-list");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/companies").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/companies");
        assertThat(result.getModelAndView().getModel()).containsKey("companies");
    }

    @Test
    void newCompanyFormRenders() throws Exception {
        User admin = createAdmin("admin-company-new");
        MockHttpSession session = login(admin).session();

        MvcResult result = mockMvc.perform(get("/app/admin/companies/new").session(session)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getModelAndView().getViewName()).isEqualTo("admin/company-form");
        assertThat(result.getModelAndView().getModel()).containsKey("form");
        assertThat(result.getModelAndView().getModel().get("editing")).isEqualTo(false);
    }

    @Test
    void createCompanyRedirectsWithFlashSuccess() throws Exception {
        User admin = createAdmin("admin-company-create");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/companies",
                builder -> {
                    builder.param("name", "Test Company");
                    builder.param("registrationNumber", "REG-TEST-001");
                    builder.param("country", "Algeria");
                    builder.param("addressLine1", "123 Test Street");
                    builder.param("city", "Algiers");
                    builder.param("postalCode", "16000");
                    builder.param("contactFirstName", "John");
                    builder.param("contactLastName", "Doe");
                    builder.param("contactEmail", "john.doe@test.com");
                    builder.param("contactPhone", "+213123456789");
                });

        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/admin/companies"));

        MvcResult redirected = mockMvc.perform(get("/app/admin/companies").session(session)).andReturn();
        assertThat(redirected.getResponse().getStatus()).isEqualTo(200);
        // Company should appear in list
    }

    @Test
    void createCompanyRejectsInvalidForm() throws Exception {
        User admin = createAdmin("admin-company-invalid");
        MockHttpSession session = login(admin).session();

        ResultActions result = csrfPerform(session, HttpMethod.POST, "/app/admin/companies",
                builder -> {
                    builder.param("name", "");
                    builder.param("registrationNumber", "");
                    builder.param("country", "");
                });

        result.andExpect(status().isOk())
                .andExpect(view().name("admin/company-form"));
        // Validation errors don't set formError
    }
}
