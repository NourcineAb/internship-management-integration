package com.iit.internship.http.support;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;

/**
 * Entity factories for the HTTP security tests.
 *
 * <p>Only the identity and profile records that the security layer needs are
 * built here. No {@code SpecialtyChangeRequest} workflow data and no required
 * {@code StudentSpecialtyAssignment} are introduced: the role gate and the
 * password rules operate on the user and its role only.
 */
public final class HttpFixtures {

    private HttpFixtures() {
    }

    /**
     * A {@link User} with a pre-encoded credential. The supplied hash is stored
     * verbatim, so callers control the credential state: the app's encoder for
     * managed BCrypt, or a non-BCrypt marker value for legacy accounts.
     */
    public static User user(
            String email,
            String encodedPassword,
            String firstName,
            String lastName,
            Role role) {
        return new User(email, encodedPassword, firstName, lastName, role);
    }

    public static Student student(User user, String studentNumber) {
        return new Student(user, studentNumber);
    }

    public static Teacher teacher(User user) {
        return new Teacher(user);
    }

    public static IndustrialSupervisor industrialSupervisor(String name, Company company) {
        return new IndustrialSupervisor(name, company);
    }

    public static Company company(String name, String registrationNumber, String country) {
        return new Company(name, registrationNumber, country);
    }
}
