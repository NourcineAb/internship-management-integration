package com.iit.internship.unit.service;

import static com.iit.internship.unit.service.ServiceTestFixtures.company;
import static com.iit.internship.unit.service.ServiceTestFixtures.industrial;
import static com.iit.internship.unit.service.ServiceTestFixtures.internship;
import static com.iit.internship.unit.service.ServiceTestFixtures.principal;
import static com.iit.internship.unit.service.ServiceTestFixtures.student;
import static com.iit.internship.unit.service.ServiceTestFixtures.supervision;
import static com.iit.internship.unit.service.ServiceTestFixtures.teacher;
import static com.iit.internship.unit.service.ServiceTestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.iit.internship.dto.response.GlobalSearchResponse;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.SupervisionAssignment;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.SupervisionAssignmentRepository;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.GlobalSearchService;
import com.iit.internship.validator.InternshipAccessPolicy;

/**
 * Unit tests for the role-scoped global search. Only repositories and the
 * identity provider are mocked; {@link InternshipAccessPolicy} is real, so the
 * role gate behaves exactly as in production.
 */
class GlobalSearchServiceTest {

    private InternshipRepository internshipRepository;
    private StudentRepository studentRepository;
    private CompanyRepository companyRepository;
    private SupervisionAssignmentRepository supervisionAssignmentRepository;
    private CurrentUserProvider currentUserProvider;
    private GlobalSearchService service;

    // Student 1 owns an internship hosted at company 1; teacher 2 supervises
    // student 1 and student 2; the industrial supervisor 40 is linked to user 40.
    private Student student1;
    private Student student2;
    private Teacher teacher2;
    private Company company1;
    private Company company2;
    private Internship internshipA;
    private Internship internshipB;
    private SupervisionAssignment supervisionOf1;
    private SupervisionAssignment supervisionOf2;

    @BeforeEach
    void setUp() {
        internshipRepository = mock(InternshipRepository.class);
        studentRepository = mock(StudentRepository.class);
        companyRepository = mock(CompanyRepository.class);
        supervisionAssignmentRepository = mock(SupervisionAssignmentRepository.class);
        currentUserProvider = mock(CurrentUserProvider.class);

        service = new GlobalSearchService(
                internshipRepository,
                studentRepository,
                companyRepository,
                supervisionAssignmentRepository,
                currentUserProvider,
                new InternshipAccessPolicy());

        student1 = student(1);
        student2 = student(2);
        teacher2 = teacher(2);
        company1 = company(1);
        company1.setName("TunisoData");
        company1.setCountry("Tunisia");
        company2 = company(2);
        company2.setName("MedTech Lab");
        company2.setCountry("France");

        internshipA = internship(101, student1, InternshipStatus.IN_PROGRESS,
                InternshipType.PFE, InternshipLocation.COMPANY);
        internshipA.setTitle("Data Engineering PFE");
        internshipA.setCompany(company1);

        internshipB = internship(102, student2, InternshipStatus.DRAFT,
                InternshipType.INITIAL, InternshipLocation.UNIVERSITY);
        internshipB.setTitle("Bench Lab Internship");

        supervisionOf1 = supervision(201, student1, teacher2);
        supervisionOf2 = supervision(202, student2, teacher2);
        internshipA.setSupervision(supervisionOf1);
    }

    // ------------------------------------------------------------------
    // Admin: reads everything.
    // ------------------------------------------------------------------

    @Test
    void adminSearchMatchesInternshipStudentAndCompany() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        when(internshipRepository.findAllByOrderByIdAsc())
                .thenReturn(List.of(internshipA, internshipB));
        when(studentRepository.findAll()).thenReturn(List.of(student1, student2));
        when(companyRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(company1, company2));

        GlobalSearchResponse byTitle = service.search("data");
        assertThat(byTitle.getInternships()).hasSize(1);
        assertThat(byTitle.getInternships().get(0).getId()).isEqualTo(101L);
        assertThat(byTitle.getInternships().get(0).getStudentName()).contains("First");
        assertThat(byTitle.getInternships().get(0).getCompanyName()).isEqualTo("TunisoData");

        GlobalSearchResponse byStudent = service.search("stu-1");
        assertThat(byStudent.getStudents()).hasSize(1);
        assertThat(byStudent.getStudents().get(0).getId()).isEqualTo(1L);
        assertThat(byStudent.getStudents().get(0).getStudentNumber()).isEqualTo("STU-1");

        GlobalSearchResponse byCountry = service.search("tunisia");
        assertThat(byCountry.getCompanies()).extracting("id").containsExactly(1L);
    }

    @Test
    void adminMatchIsCaseInsensitiveAndBlankQueryIsEmpty() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(9, Role.PEDAGOGICAL_ADMIN));
        when(internshipRepository.findAllByOrderByIdAsc())
                .thenReturn(List.of(internshipA, internshipB));
        when(studentRepository.findAll()).thenReturn(List.of());
        when(companyRepository.findAllByOrderByNameAsc()).thenReturn(List.of());

        GlobalSearchResponse result = service.search("DATA");
        assertThat(result.getInternships()).hasSize(1);
        assertThat(result.getInternships().get(0).getTitle()).isEqualTo("Data Engineering PFE");

        GlobalSearchResponse blank = service.search("   ");
        assertThat(blank.getInternships()).isEmpty();
        assertThat(blank.getStudents()).isEmpty();
        assertThat(blank.getCompanies()).isEmpty();
        // The repository was queried exactly once: for the "DATA" search only.
        verify(internshipRepository, org.mockito.Mockito.times(1)).findAllByOrderByIdAsc();
    }

    // ------------------------------------------------------------------
    // Student: own internships, own record, own companies only.
    // ------------------------------------------------------------------

    @Test
    void studentSearchIsScopedToOwnData() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(1, Role.STUDENT));
        when(internshipRepository.findByStudentIdOrderByIdAsc(1L))
                .thenReturn(List.of(internshipA));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student1));

        GlobalSearchResponse own = service.search("tuniso");
        assertThat(own.getInternships()).hasSize(1);
        assertThat(own.getCompanies()).extracting("id").containsExactly(1L);
        // The student group only matches names, email and student numbers.
        assertThat(own.getStudents()).isEmpty();

        GlobalSearchResponse bySelf = service.search("stu");
        assertThat(bySelf.getStudents()).extracting("id").containsExactly(1L);
        assertThat(bySelf.getInternships()).isEmpty();
        assertThat(bySelf.getCompanies()).isEmpty();

        GlobalSearchResponse foreign = service.search("bench");
        assertThat(foreign.getInternships()).isEmpty();
        assertThat(foreign.getCompanies()).isEmpty();
        assertThat(foreign.getStudents()).isEmpty();
    }

    // ------------------------------------------------------------------
    // Teacher: assigned internships and assigned students.
    // ------------------------------------------------------------------

    @Test
    void teacherSearchSeesAssignedStudentsAndInternships() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(internshipRepository.findBySupervisionTeacherIdOrderByIdAsc(2L))
                .thenReturn(List.of(internshipA, internshipB));
        when(supervisionAssignmentRepository.findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L))
                .thenReturn(List.of(supervisionOf1, supervisionOf2));

        GlobalSearchResponse result = service.search("first");
        assertThat(result.getInternships()).hasSize(2);
        assertThat(result.getStudents()).extracting("id").containsExactly(1L, 2L);
        // No company name, city, country or contact contains "first".
        assertThat(result.getCompanies()).isEmpty();
    }

    @Test
    void teacherSearchDoesNotLeakUnassignedInternships() {
        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(2, Role.SUPERVISOR_TEACHER));
        when(internshipRepository.findBySupervisionTeacherIdOrderByIdAsc(2L))
                .thenReturn(List.of(internshipA));
        when(supervisionAssignmentRepository.findByTeacherUserIdOrderByAcademicYearDescIdDesc(2L))
                .thenReturn(List.of(supervisionOf1));

        GlobalSearchResponse result = service.search("bench");
        assertThat(result.getInternships()).isEmpty();
        assertThat(result.getStudents()).isEmpty();
    }

    // ------------------------------------------------------------------
    // Industrial supervisor: internships assigned to their user account.
    // ------------------------------------------------------------------

    @Test
    void industrialSupervisorSearchIsScopedToAssignedInternships() {
        User industrialUser = user(40, Role.INDUSTRIAL_SUPERVISOR);
        internshipA.setIndustrialSupervisor(industrial(4, industrialUser, company1));

        when(currentUserProvider.requirePrincipal())
                .thenReturn(principal(40, Role.INDUSTRIAL_SUPERVISOR));
        when(internshipRepository.findByIndustrialSupervisorUserIdOrderByIdAsc(40L))
                .thenReturn(List.of(internshipA));

        GlobalSearchResponse byCompany = service.search("data");
        assertThat(byCompany.getInternships()).hasSize(1);
        assertThat(byCompany.getInternships().get(0).getId()).isEqualTo(101L);
        // "TunisoData" matches, and the student record does not.
        assertThat(byCompany.getCompanies()).extracting("id").containsExactly(1L);
        assertThat(byCompany.getStudents()).isEmpty();

        GlobalSearchResponse byNumber = service.search("stu");
        assertThat(byNumber.getInternships()).isEmpty();
        assertThat(byNumber.getCompanies()).isEmpty();
        assertThat(byNumber.getStudents()).extracting("id").containsExactly(1L);
    }
}
