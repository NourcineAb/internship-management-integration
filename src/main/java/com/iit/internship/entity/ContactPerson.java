package com.iit.internship.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Company contact details embedded in {@link Company}.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class ContactPerson {

    @Column(name = "contact_first_name", length = 100)
    private String firstName;

    @Column(name = "contact_last_name", length = 100)
    private String lastName;

    @Column(name = "contact_email", length = 255)
    private String email;

    @Column(name = "contact_phone", length = 30)
    private String phone;

    public ContactPerson(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }
}
