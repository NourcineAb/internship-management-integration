package com.iit.internship.controller.web;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.function.Supplier;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.internship.controller.web.support.Crumb;
import com.iit.internship.controller.web.support.InternshipRow;
import com.iit.internship.controller.web.support.Option;
import com.iit.internship.controller.web.support.UiFormat;
import com.iit.internship.controller.web.support.WebControllerSupport;
import com.iit.internship.dto.request.CompanyCreateRequest;
import com.iit.internship.dto.request.CompanyUpdateRequest;
import com.iit.internship.dto.request.InternshipReasonRequest;
import com.iit.internship.dto.request.StudentCreateRequest;
import com.iit.internship.dto.request.StudentUpdateRequest;
import com.iit.internship.dto.request.SupervisionAssignmentCreateRequest;
import com.iit.internship.dto.request.TeacherCreateRequest;
import com.iit.internship.dto.request.TeacherUpdateRequest;
import com.iit.internship.dto.response.CompanyResponse;
import com.iit.internship.dto.response.InternshipResponse;
import com.iit.internship.dto.response.InternshipStatsResponse;
import com.iit.internship.dto.response.StudentCreationResponse;
import com.iit.internship.dto.response.StudentPasswordResetResponse;
import com.iit.internship.dto.response.StudentResponse;
import com.iit.internship.dto.response.SupervisionAssignmentResponse;
import com.iit.internship.dto.response.TeacherCreationResponse;
import com.iit.internship.dto.response.TeacherResponse;
import com.iit.internship.entity.AcademicTitle;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.service.AdminService;
import com.iit.internship.service.CompanyService;
import com.iit.internship.service.InternshipService;

import jakarta.validation.Valid;

/**
 * Pedagogical administrator space. Every operation goes through the existing
 * services, which enforce the role again with {@code CurrentUserProvider}.
 */
@Controller
@RequestMapping("/app/admin")
public class AdminWebController extends WebControllerSupport {

    private static final String HOME = "/app/admin";

    private Crumb root() {
        return Crumb.of(msg("admin.page.dashboard"), HOME);
    }

    /** Share of a statistic, for the distribution bars. */
    public record Segment(String key, String label, String tone, long count, double percent) {
    }

    private final AdminService adminService;
    private final CompanyService companyService;
    private final InternshipService internshipService;
    private final UiFormat ui;

    public AdminWebController(
            MessageSource messages,
            AdminService adminService,
            CompanyService companyService,
            InternshipService internshipService,
            UiFormat ui) {
        super(messages);
        this.adminService = adminService;
        this.companyService = companyService;
        this.internshipService = internshipService;
        this.ui = ui;
    }

    /* ------------------------------ Dashboard ------------------------------ */

    @GetMapping
    String dashboard(Model model) {
        InternshipStatsResponse stats = adminService.getInternshipStats();
        List<StudentResponse> students = adminService.listStudents();
        List<TeacherResponse> teachers = adminService.listTeachers();
        List<CompanyResponse> companies = companyService.findAll();
        Map<Long, String> names = studentNames(students);

        List<InternshipRow> recent = internshipService.findAllForCurrentPrincipal().stream()
                .sorted(Comparator.comparing(InternshipResponse::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .map(i -> new InternshipRow(i, names.getOrDefault(i.getStudentId(), msg("admin.student-fallback") + " #" + i.getStudentId())))
                .toList();

        model.addAttribute("stats", stats);
        model.addAttribute("statusSegments", segments(stats.getByStatus(), stats.getTotal(), "InternshipStatus"));
        model.addAttribute("typeSegments", segments(stats.getByType(), stats.getTotal(), "InternshipType"));
        model.addAttribute("studentCount", students.size());
        model.addAttribute("teacherCount", teachers.size());
        model.addAttribute("companyCount", companies.size());
        model.addAttribute("submittedCount", stats.getByStatus().getOrDefault("SUBMITTED", 0L));
        model.addAttribute("inProgressCount", stats.getByStatus().getOrDefault("IN_PROGRESS", 0L));
        model.addAttribute("recent", recent);
        return page(model, "admin/dashboard", "dashboard", msg("admin.page.dashboard"),
                Crumb.current(msg("admin.page.dashboard")));
    }

    /* ------------------------------ Internships ------------------------------ */

    @GetMapping("/internships")
    String internships(@RequestParam(name = "status", required = false) InternshipStatus status, Model model) {
        Map<Long, String> names = studentNames(adminService.listStudents());
        List<InternshipResponse> all = internshipService.findAllForCurrentPrincipal();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (InternshipStatus value : InternshipStatus.values()) {
            counts.put(value.name(), all.stream().filter(i -> i.getStatus() == value).count());
        }
        List<InternshipRow> rows = all.stream()
                .filter(i -> status == null || i.getStatus() == status)
                .sorted(Comparator.comparing(InternshipResponse::getId, Comparator.reverseOrder()))
                .map(i -> new InternshipRow(i, names.getOrDefault(i.getStudentId(), msg("admin.student-fallback") + " #" + i.getStudentId())))
                .toList();

        model.addAttribute("rows", rows);
        model.addAttribute("total", all.size());
        model.addAttribute("counts", counts);
        model.addAttribute("statuses", InternshipStatus.values());
        model.addAttribute("activeStatus", status == null ? null : status.name());
        return page(model, "admin/internships", "internships", msg("admin.page.internships"),
                root(), Crumb.current(msg("admin.page.internships")));
    }

    @GetMapping("/internships/{id}")
    String internship(@PathVariable Long id, Model model) {
        InternshipResponse internship = internshipService.requireByIdForReader(id);
        StudentResponse student = null;
        try {
            student = adminService.getStudent(internship.getStudentId());
        } catch (NoSuchElementException ignored) {
            // The detail page still renders without the student profile.
        }
        model.addAttribute("internship", internship);
        model.addAttribute("student", student);
        model.addAttribute("history", internshipService.listStatusHistoryForReader(id));
        return page(model, "admin/internship-detail", "internships", internship.getTitle(),
                root(), Crumb.of(msg("admin.page.internships"), HOME + "/internships"),
                Crumb.current(msg("admin.page.internship-detail")));
    }

    @PostMapping("/internships/{id}/validate")
    String validateInternship(@PathVariable Long id, RedirectAttributes redirect) {
        return transition(id, msg("admin.flash.internship-validated"), () -> internshipService.validateForCurrentAdmin(id), redirect);
    }

    @PostMapping("/internships/{id}/reject")
    String rejectInternship(
            @PathVariable Long id,
            @Valid @ModelAttribute("reasonForm") InternshipReasonRequest form,
            BindingResult result,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            failure(redirect, msg("admin.error.reject-reason-required"));
            return internshipRedirect(id);
        }
        return transition(id, msg("admin.flash.internship-rejected"),
                () -> internshipService.rejectForCurrentAdmin(id, form), redirect);
    }

    @PostMapping("/internships/{id}/start")
    String startInternship(@PathVariable Long id, RedirectAttributes redirect) {
        return transition(id, msg("admin.flash.internship-started"), () -> internshipService.startForCurrentAdmin(id), redirect);
    }

    @PostMapping("/internships/{id}/complete")
    String completeInternship(@PathVariable Long id, RedirectAttributes redirect) {
        return transition(id, msg("admin.flash.internship-completed"), () -> internshipService.completeForCurrentAdmin(id), redirect);
    }

    @PostMapping("/internships/{id}/cancel")
    String cancelInternship(
            @PathVariable Long id,
            @Valid @ModelAttribute("reasonForm") InternshipReasonRequest form,
            BindingResult result,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            failure(redirect, msg("admin.error.cancel-reason-required"));
            return internshipRedirect(id);
        }
        return transition(id, msg("admin.flash.internship-cancelled"),
                () -> internshipService.cancelForCurrentAdmin(id, form), redirect);
    }

    private String transition(Long id, String successMessage, Supplier<?> action, RedirectAttributes redirect) {
        try {
            action.get();
            success(redirect, successMessage);
        } catch (RuntimeException exception) {
            failure(redirect, businessMessage(exception, msg("admin.error.transition-not-allowed")));
        }
        return internshipRedirect(id);
    }

    private String internshipRedirect(Long id) {
        return "redirect:" + HOME + "/internships/" + id;
    }

    /* ------------------------------ Students ------------------------------ */

    @GetMapping("/students")
    String students(Model model) {
        model.addAttribute("students", adminService.listStudents());
        return page(model, "admin/students", "students", msg("admin.page.students"),
                root(), Crumb.current(msg("admin.page.students")));
    }

    @GetMapping("/students/new")
    String newStudent(Model model) {
        model.addAttribute("form", new StudentCreateRequest());
        return studentForm(model, false, null);
    }

    @PostMapping("/students")
    String createStudent(
            @Valid @ModelAttribute("form") StudentCreateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return studentForm(model, false, null);
        }
        try {
            StudentCreationResponse created = adminService.createStudent(form);
            // PRG: the one-time password travels in the session-backed flash map,
            // never in the URL and never in the database.
            redirect.addFlashAttribute("kind", "student");
            redirect.addFlashAttribute("accountName",
                    ui.fullName(created.getProfile().getFirstName(), created.getProfile().getLastName()));
            redirect.addFlashAttribute("accountEmail", created.getProfile().getEmail());
            redirect.addFlashAttribute("temporaryPassword", created.getTemporaryPassword());
            redirect.addFlashAttribute("backUrl", HOME + "/students");
            redirect.addFlashAttribute("backLabel", msg("admin.account-created.back-students"));
            return "redirect:" + HOME + "/account-created";
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.account-create")));
            return studentForm(model, false, null);
        }
    }

    @GetMapping("/students/{id}/edit")
    String editStudent(@PathVariable Long id, Model model) {
        StudentResponse student = adminService.getStudent(id);
        StudentUpdateRequest form = new StudentUpdateRequest();
        form.setStudentNumber(student.getStudentNumber());
        form.setProgram(student.getProgram());
        form.setYearOfStudy(student.getYearOfStudy());
        form.setPhone(student.getPhone());
        model.addAttribute("form", form);
        return studentForm(model, true, student);
    }

    @PostMapping("/students/{id}")
    String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") StudentUpdateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        StudentResponse student = adminService.getStudent(id);
        if (result.hasErrors()) {
            return studentForm(model, true, student);
        }
        try {
            adminService.updateStudent(id, form);
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.update-failed")));
            return studentForm(model, true, student);
        }
        success(redirect, msg("admin.flash.student-updated",
                ui.fullName(student.getFirstName(), student.getLastName())));
        return "redirect:" + HOME + "/students";
    }

    /**
     * Displays the password reset confirmation page with the one-time temporary password.
     * Uses the same PRG pattern as account creation.
     */
    @GetMapping("/students/password-reset")
    String passwordResetConfirmation(Model model, RedirectAttributes redirect) {
        if (!model.containsAttribute("temporaryPassword")) {
            failure(redirect, msg("admin.error.temp-password-unavailable"));
            return "redirect:" + HOME + "/students";
        }
        return page(model, "admin/password-reset", "students", msg("admin.page.password-reset"),
                root(), Crumb.of(msg("admin.page.students"), HOME + "/students"),
                Crumb.current(msg("admin.page.password-reset")));
    }

    /**
     * Resets the student password and redirects to the confirmation page via PRG.
     */
    @PostMapping("/students/{id}/reset-password")
    String resetStudentPassword(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {
        StudentResponse student = adminService.getStudent(id);
        try {
            StudentPasswordResetResponse reset = adminService.resetStudentPassword(id);
            // PRG: the one-time password travels in the session-backed flash map
            redirect.addFlashAttribute("kind", "student");
            redirect.addFlashAttribute("accountName",
                    ui.fullName(reset.getProfile().getFirstName(), reset.getProfile().getLastName()));
            redirect.addFlashAttribute("accountEmail", reset.getProfile().getEmail());
            redirect.addFlashAttribute("temporaryPassword", reset.getTemporaryPassword());
            redirect.addFlashAttribute("backUrl", HOME + "/students");
            redirect.addFlashAttribute("backLabel", msg("admin.account-created.back-students"));
            return "redirect:" + HOME + "/students/password-reset";
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.password-reset")));
            return studentForm(model, true, student);
        }
    }

    private String studentForm(Model model, boolean editing, StudentResponse student) {
        model.addAttribute("editing", editing);
        model.addAttribute("student", student);
        return page(model, "admin/student-form", "students",
                msg(editing ? "admin.page.student-edit" : "admin.page.student-new"),
                root(), Crumb.of(msg("admin.page.students"), HOME + "/students"),
                Crumb.current(msg(editing ? "admin.page.modification" : "admin.page.student-new")));
    }

    /* ------------------------------ Teachers ------------------------------ */

    @GetMapping("/teachers")
    String teachers(Model model) {
        model.addAttribute("teachers", adminService.listTeachers());
        return page(model, "admin/teachers", "teachers", msg("admin.page.teachers"),
                root(), Crumb.current(msg("admin.page.teachers")));
    }

    @GetMapping("/teachers/new")
    String newTeacher(Model model) {
        model.addAttribute("form", new TeacherCreateRequest());
        return teacherForm(model, false, null);
    }

    @PostMapping("/teachers")
    String createTeacher(
            @Valid @ModelAttribute("form") TeacherCreateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return teacherForm(model, false, null);
        }
        try {
            TeacherCreationResponse created = adminService.createTeacher(form);
            // PRG: the one-time password travels in the session-backed flash map,
            // never in the URL and never in the database.
            redirect.addFlashAttribute("kind", "teacher");
            redirect.addFlashAttribute("accountName",
                    ui.fullName(created.getProfile().getFirstName(), created.getProfile().getLastName()));
            redirect.addFlashAttribute("accountEmail", created.getProfile().getEmail());
            redirect.addFlashAttribute("temporaryPassword", created.getTemporaryPassword());
            redirect.addFlashAttribute("backUrl", HOME + "/teachers");
            redirect.addFlashAttribute("backLabel", msg("admin.account-created.back-teachers"));
            return "redirect:" + HOME + "/account-created";
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.account-create")));
            return teacherForm(model, false, null);
        }
    }

    /* ------------------------- Account confirmation ------------------------ */

    /**
     * PRG confirmation step. The flash map is consumed on this first GET, so a
     * refresh cannot replay the creation POST or show the password again.
     */
    @GetMapping("/account-created")
    String accountCreated(Model model, RedirectAttributes redirect) {
        if (!model.containsAttribute("temporaryPassword")) {
            failure(redirect, msg("admin.error.temp-password-unavailable"));
            return "redirect:" + HOME;
        }
        boolean teacher = "teacher".equals(model.asMap().get("kind"));
        return page(model, "admin/account-created", teacher ? "teachers" : "students",
                msg("admin.page.account-created"),
                root(), Crumb.of(msg(teacher ? "admin.page.teachers" : "admin.page.students"),
                        teacher ? HOME + "/teachers" : HOME + "/students"),
                Crumb.current(msg("admin.page.account-created")));
    }

    @GetMapping("/teachers/{id}/edit")
    String editTeacher(@PathVariable Long id, Model model) {
        TeacherResponse teacher = adminService.getTeacher(id);
        TeacherUpdateRequest form = new TeacherUpdateRequest();
        form.setTitle(teacher.getTitle());
        form.setDepartment(teacher.getDepartment());
        form.setOffice(teacher.getOffice());
        form.setPhone(teacher.getPhone());
        model.addAttribute("form", form);
        return teacherForm(model, true, teacher);
    }

    @PostMapping("/teachers/{id}")
    String updateTeacher(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") TeacherUpdateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        TeacherResponse teacher = adminService.getTeacher(id);
        if (result.hasErrors()) {
            return teacherForm(model, true, teacher);
        }
        try {
            adminService.updateTeacher(id, form);
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.update-failed")));
            return teacherForm(model, true, teacher);
        }
        success(redirect, msg("admin.flash.teacher-updated",
                ui.fullName(teacher.getFirstName(), teacher.getLastName())));
        return "redirect:" + HOME + "/teachers";
    }

    private String teacherForm(Model model, boolean editing, TeacherResponse teacher) {
        model.addAttribute("editing", editing);
        model.addAttribute("teacher", teacher);
        model.addAttribute("titles", Option.of(AcademicTitle.class, ui));
        return page(model, "admin/teacher-form", "teachers",
                msg(editing ? "admin.page.teacher-edit" : "admin.page.teacher-new"),
                root(), Crumb.of(msg("admin.page.teachers"), HOME + "/teachers"),
                Crumb.current(msg(editing ? "admin.page.modification" : "admin.page.teacher-new")));
    }

    /* ------------------------------ Companies ------------------------------ */

    @GetMapping("/companies")
    String companies(Model model) {
        model.addAttribute("companies", companyService.findAll());
        return page(model, "admin/companies", "companies", msg("admin.page.companies"),
                root(), Crumb.current(msg("admin.page.companies")));
    }

    @GetMapping("/companies/new")
    String newCompany(Model model) {
        model.addAttribute("form", new CompanyCreateRequest());
        return companyForm(model, false, null);
    }

    @PostMapping("/companies")
    String createCompany(
            @Valid @ModelAttribute("form") CompanyCreateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return companyForm(model, false, null);
        }
        try {
            CompanyResponse created = companyService.create(form);
            success(redirect, msg("admin.flash.company-created", created.getName()));
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.company-save")));
            return companyForm(model, false, null);
        }
        return "redirect:" + HOME + "/companies";
    }

    @GetMapping("/companies/{id}/edit")
    String editCompany(@PathVariable Long id, Model model) {
        CompanyResponse company = companyService.requireById(id);
        CompanyUpdateRequest form = new CompanyUpdateRequest();
        form.setName(company.getName());
        form.setRegistrationNumber(company.getRegistrationNumber());
        form.setCountry(company.getCountry());
        form.setAddressLine1(company.getAddressLine1());
        form.setAddressLine2(company.getAddressLine2());
        form.setPostalCode(company.getPostalCode());
        form.setCity(company.getCity());
        form.setContactFirstName(company.getContactFirstName());
        form.setContactLastName(company.getContactLastName());
        form.setContactEmail(company.getContactEmail());
        form.setContactPhone(company.getContactPhone());
        model.addAttribute("form", form);
        return companyForm(model, true, company);
    }

    @PostMapping("/companies/{id}")
    String updateCompany(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") CompanyUpdateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        CompanyResponse company = companyService.requireById(id);
        if (result.hasErrors()) {
            return companyForm(model, true, company);
        }
        try {
            companyService.update(id, form);
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.update-failed")));
            return companyForm(model, true, company);
        }
        success(redirect, msg("admin.flash.company-updated", form.getName()));
        return "redirect:" + HOME + "/companies";
    }

    private String companyForm(Model model, boolean editing, CompanyResponse company) {
        model.addAttribute("editing", editing);
        model.addAttribute("company", company);
        return page(model, "admin/company-form", "companies",
                msg(editing ? "admin.page.company-edit" : "admin.page.company-new"),
                root(), Crumb.of(msg("admin.page.companies"), HOME + "/companies"),
                Crumb.current(msg(editing ? "admin.page.modification" : "admin.page.company-new")));
    }

    /* ------------------------------ Assignments ------------------------------ */

    @GetMapping("/assignments")
    String assignments(Model model) {
        model.addAttribute("form", new SupervisionAssignmentCreateRequest());
        return assignmentsPage(model);
    }

    @PostMapping("/assignments")
    String createAssignment(
            @Valid @ModelAttribute("form") SupervisionAssignmentCreateRequest form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return assignmentsPage(model);
        }
        try {
            adminService.createSupervisionAssignment(form);
        } catch (RuntimeException exception) {
            model.addAttribute("formError", businessMessage(exception, msg("admin.error.assignment-create")));
            return assignmentsPage(model);
        }
        success(redirect, msg("admin.flash.assignment-saved"));
        return "redirect:" + HOME + "/assignments";
    }

    private String assignmentsPage(Model model) {
        List<StudentResponse> students = adminService.listStudents();
        List<TeacherResponse> teachers = adminService.listTeachers();
        Map<Long, String> studentNames = studentNames(students);
        Map<Long, String> teacherNames = teachers.stream().collect(Collectors.toMap(
                TeacherResponse::getId, t -> ui.fullName(t.getFirstName(), t.getLastName()), (a, b) -> a));

        List<AssignmentRow> rows = adminService.listSupervisionAssignments().stream()
                .sorted(Comparator.comparing(SupervisionAssignmentResponse::getAcademicYear,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(a -> new AssignmentRow(
                        a,
                        studentNames.getOrDefault(a.getStudentId(), msg("admin.student-fallback") + " #" + a.getStudentId()),
                        teacherNames.getOrDefault(a.getTeacherId(), "Enseignant #" + a.getTeacherId())))
                .toList();

        model.addAttribute("rows", rows);
        model.addAttribute("studentOptions", students.stream()
                .map(s -> new Option(String.valueOf(s.getId()),
                        ui.fullName(s.getFirstName(), s.getLastName()) + " · " + s.getStudentNumber()))
                .toList());
        model.addAttribute("teacherOptions", teachers.stream()
                .map(t -> new Option(String.valueOf(t.getId()), ui.fullName(t.getFirstName(), t.getLastName())))
                .toList());
        return page(model, "admin/assignments", "assignments", msg("admin.page.assignments"),
                root(), Crumb.current(msg("admin.page.assignments")));
    }

    public record AssignmentRow(SupervisionAssignmentResponse assignment, String studentName, String teacherName) {
    }

    /* ------------------------------ Helpers ------------------------------ */

    private Map<Long, String> studentNames(List<StudentResponse> students) {
        return students.stream().collect(Collectors.toMap(
                StudentResponse::getId,
                s -> ui.fullName(s.getFirstName(), s.getLastName()),
                (a, b) -> a));
    }

    private List<Segment> segments(Map<String, Long> values, long total, String enumType) {
        return values.entrySet().stream()
                .map(entry -> new Segment(
                        entry.getKey(),
                        ui.labelOf(enumType, entry.getKey()),
                        ui.toneOf(enumType, entry.getKey()),
                        entry.getValue(),
                        total == 0 ? 0 : Math.round(entry.getValue() * 1000.0 / total) / 10.0))
                .toList();
    }
}
