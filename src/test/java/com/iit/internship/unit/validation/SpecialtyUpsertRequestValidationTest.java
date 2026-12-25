package com.iit.internship.unit.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.iit.internship.dto.request.SpecialtyUpsertRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class SpecialtyUpsertRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidSpecialtyFields() {
        SpecialtyUpsertRequest request =
                new SpecialtyUpsertRequest("INFO", "Informatique", "Génie logiciel", true);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsBlankFieldsAndMissingActiveState() {
        SpecialtyUpsertRequest request = new SpecialtyUpsertRequest(" ", " ", null, null);

        assertThat(fieldNames(validator.validate(request)))
                .contains("code", "name", "active");
    }

    @Test
    void rejectsValuesThatExceedDatabaseLengths() {
        SpecialtyUpsertRequest request = new SpecialtyUpsertRequest(
                "C".repeat(51),
                "N".repeat(151),
                "D".repeat(1001),
                true);

        assertThat(fieldNames(validator.validate(request)))
                .contains("code", "name", "description");
    }

    private Set<String> fieldNames(Set<ConstraintViolation<SpecialtyUpsertRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}
