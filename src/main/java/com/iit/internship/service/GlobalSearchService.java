package com.iit.internship.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.response.GlobalSearchCompanyHit;
import com.iit.internship.dto.response.GlobalSearchInternshipHit;
import com.iit.internship.dto.response.GlobalSearchResponse;
import com.iit.internship.dto.response.GlobalSearchStudentHit;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.User;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.validator.InternshipAccessPolicy;

/**
 * Role-scoped global search over internships, students and companies.
 *
 * <p>The caller's readable scope is first reduced to concrete entity lists —
 * the same scoping as {@link InternshipService#findAllForCurrentPrincipal()},
 * extended with the student and company views each role can read — and the
 * query is then matched in memory. A result can therefore never leak data
 * outside the caller's role. Every identity value comes from
 * {@link CurrentUserProvider}; no client-supplied user id is accepted.
 */
@Service
@Transactional(readOnly = true)
public class GlobalSearchService {

    /** Maximum hits per group so the topbar dropdown stays bounded. */
    static final int MAX_HITS_PER_GROUP = 20;

    private final InternshipRepository internshipRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final SupervisionAssignmentRepository supervisionAssignmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final InternshipAccessPolicy accessPolicy;

    public GlobalSearchService(
            InternshipRepository internshipRepository,
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            SupervisionAssignmentRepository supervisionAssignmentRepository,
            CurrentUserProvider currentUserProvider,
            InternshipAccessPolicy accessPolicy) {
        this.internshipRepository = internshipRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.supervisionAssignmentRepository = supervisionAssignmentRepository;
        this.currentUserProvider = currentUserProvider;
        this.accessPolicy = accessPolicy;
    }

    /** Searches the caller's readable scope; blank queries return empty groups. */
    public GlobalSearchResponse search(String rawQuery) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipal();
        Role role = accessPolicy.requireKnownRole(principal);
        String query = normalize(rawQuery);

        if (query.isEmpty()) {
            return new GlobalSearchResponse(rawQuery, List.of(), List.of(), List.of());
        }

        List<Internship> internships = scopedInternships(principal, role);
        List<Student> students = scopedStudents(principal, role, internships);
        List<Company> companies = scopedCompanies(role, internships);

        List<GlobalSearchInternshipHit> internshipHits = internships.stream()
                .filter(internship -> matches(query,
                        internship.getTitle(),
                        fullNameOf(internship.getStudent()),
                        internship.getCompany() == null ? null : internship.getCompany().getName(),
                        internship.getType() == null ? null : internship.getType().name(),
                        internship.getLocation() == null ? null : internship.getLocation().name()))
                .map(this::toInternshipHit)
                .limit(MAX_HITS_PER_GROUP)
                .toList();

        List<GlobalSearchStudentHit> studentHits = students.stream()
                .filter(student -> {
                    User user = student.getUser();
                    return matches(query,
                            user == null ? null : user.getFirstName(),
                            user == null ? null : user.getLastName(),
                            user == null ? null : user.getEmail(),
                            student.getStudentNumber());
                })
                .map(this::toStudentHit)
                .limit(MAX_HITS_PER_GROUP)
                .toList();

        List<GlobalSearchCompanyHit> companyHits = companies.stream()
                .filter(company -> matches(query,
                        company.getName(),
                        company.getRegistrationNumber(),
                        company.getCountry(),
                        company.getAddress() == null ? null : company.getAddress().getCity(),
                        contactNameOf(company)))
                .map(this::toCompanyHit)
                .limit(MAX_HITS_PER_GROUP)
                .toList();

        return new GlobalSearchResponse(rawQuery, internshipHits, studentHits, companyHits);
    }

    // ------------------------------------------------------------------
    // Role-scoped entity lists
    // ------------------------------------------------------------------

    private List<Internship> scopedInternships(ApplicationUserPrincipal principal, Role role) {
        Long userId = principal.getUserId();
        return switch (role) {
            case PEDAGOGICAL_ADMIN -> internshipRepository.findAllByOrderByIdAsc();
            case STUDENT -> internshipRepository.findByStudentIdOrderByIdAsc(userId);
            case SUPERVISOR_TEACHER ->
                    internshipRepository.findBySupervisionTeacherIdOrderByIdAsc(userId);
            case INDUSTRIAL_SUPERVISOR ->
                    internshipRepository.findByIndustrialSupervisorUserIdOrderByIdAsc(userId);
        };
    }

    private List<Student> scopedStudents(
            ApplicationUserPrincipal principal, Role role, List<Internship> internships) {
        return switch (role) {
            case PEDAGOGICAL_ADMIN ->
                    sortByNames(studentRepository.findAll(),
                            student -> lastNameOf(student.getUser()),
                            student -> firstNameOf(student.getUser()));
            case STUDENT ->
                    studentRepository.findById(principal.getUserId())
                            .map(List::of)
                            .orElseGet(List::of);
            case SUPERVISOR_TEACHER ->
                    distinctBy(
                            supervisionAssignmentRepository
                                    .findByTeacherUserIdOrderByAcademicYearDescIdDesc(principal.getUserId())
                                    .stream()
                                    .map(SupervisionAssignment::getStudent)
                                    .filter(Objects::nonNull)
                                    .toList(),
                            Student::getId,
                            student -> lastNameOf(student.getUser()),
                            student -> firstNameOf(student.getUser()));
            case INDUSTRIAL_SUPERVISOR ->
                    distinctBy(
                            internships.stream()
                                    .map(Internship::getStudent)
                                    .filter(Objects::nonNull)
                                    .toList(),
                            Student::getId,
                            student -> lastNameOf(student.getUser()),
                            student -> firstNameOf(student.getUser()));
        };
    }

    private List<Company> scopedCompanies(Role role, List<Internship> internships) {
        if (role == Role.PEDAGOGICAL_ADMIN) {
            return companyRepository.findAllByOrderByNameAsc();
        }
        return distinctBy(
                internships.stream()
                        .map(Internship::getCompany)
                        .filter(Objects::nonNull)
                        .toList(),
                Company::getId,
                Company::getName,
                Company::getName);
    }

    // ------------------------------------------------------------------
    // Hit mapping and matching helpers
    // ------------------------------------------------------------------

    private GlobalSearchInternshipHit toInternshipHit(Internship internship) {
        return new GlobalSearchInternshipHit(
                internship.getId(),
                internship.getTitle(),
                fullNameOf(internship.getStudent()),
                internship.getCompany() == null ? null : internship.getCompany().getName(),
                internship.getStatus(),
                internship.getType(),
                internship.getLocation());
    }

    private GlobalSearchStudentHit toStudentHit(Student student) {
        User user = student.getUser();
        return new GlobalSearchStudentHit(
                student.getId(),
                user == null ? null : user.getFirstName(),
                user == null ? null : user.getLastName(),
                user == null ? null : user.getEmail(),
                student.getStudentNumber());
    }

    private GlobalSearchCompanyHit toCompanyHit(Company company) {
        return new GlobalSearchCompanyHit(
                company.getId(),
                company.getName(),
                company.getAddress() == null ? null : company.getAddress().getCity(),
                company.getCountry(),
                contactNameOf(company));
    }

    private boolean matches(String query, String... fields) {
        for (String field : fields) {
            if (field != null && field.toLowerCase(Locale.ROOT).contains(query)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    }

    private String fullNameOf(Student student) {
        if (student == null || student.getUser() == null) {
            return null;
        }
        String first = student.getUser().getFirstName();
        String last = student.getUser().getLastName();
        if (first == null && last == null) {
            return null;
        }
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private String contactNameOf(Company company) {
        if (company.getContact() == null) {
            return null;
        }
        return fullNameOfParts(company.getContact().getFirstName(), company.getContact().getLastName());
    }

    private String fullNameOfParts(String first, String last) {
        if (first == null && last == null) {
            return null;
        }
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private String firstNameOf(User user) {
        return user == null ? null : user.getFirstName();
    }

    private String lastNameOf(User user) {
        return user == null ? null : user.getLastName();
    }

    /** Keeps the first occurrence per key, then sorts by name (nulls last). */
    private <T> List<T> distinctBy(
            List<T> items,
            java.util.function.Function<T, ?> keyOf,
            java.util.function.Function<T, String> lastNames,
            java.util.function.Function<T, String> firstNames) {
        Map<Object, T> byKey = new LinkedHashMap<>();
        for (T item : items) {
            byKey.putIfAbsent(keyOf.apply(item), item);
        }
        return sortByNames(new ArrayList<>(byKey.values()), lastNames, firstNames);
    }

    private <T> List<T> sortByNames(List<T> items, java.util.function.Function<T, String> lastNames,
            java.util.function.Function<T, String> firstNames) {
        List<T> copy = new ArrayList<>(items);
        copy.sort(Comparator
                .comparing(lastNames.andThen(v -> v == null ? "" : v.toLowerCase(Locale.ROOT)))
                .thenComparing(firstNames.andThen(v -> v == null ? "" : v.toLowerCase(Locale.ROOT))));
        return copy;
    }
}
