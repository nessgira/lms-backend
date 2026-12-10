package be.winx.lms_backend.class_group.domain.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateClassGroupRequestTest {
    private static final String NOT_NULL_MESSAGE = "Name is a required field.";
    private static final String PATTERN_MESSAGE =
            "Name must follow the format <TOPIC>_YYYY_MM with uppercase letters, a 4-digit year, and a valid month (01-12).";
    private static final String CHARACTER_LIMIT_MESSAGE = "Name can only be 255 characters at maximum.";


    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    private Set<ConstraintViolation<CreateClassGroupRequest>> validate(String name) {
        return validator.validate(new CreateClassGroupRequest(name));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "JAVA_2025_01",
            "SPRING_2024_12",
            "WEBDEV_2026_10",
            "A_0000_09",
            "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA_2026_09"
    })
    void validName_hasNoViolations(String name) {
        assertThat(validate(name)).isEmpty();
    }

    @Test
    void nullName_violatesNotNull() {
        assertThat(validate(null))
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getMessage()).isEqualTo(NOT_NULL_MESSAGE);
                    assertThat(violation.getPropertyPath()).hasToString("name");
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "  ",
            "\n",
            "java_2025_01",
            "Java_2025_01",
            "JAVA1_2025_01",
            "_2025_01",
            "JAVA_25_01",
            "JAVA_20255_01",
            "JAVA_2025_00",
            "JAVA_2025_13",
            "JAVA_2025_1",
            "JAVA-2025-01",
            "JAVA2025_01",
            "JAVA_2025_01_X",
            " JAVA_2025_01",
            "JAVA_2025_01 "
    })
    void invalidFormat_violatesPattern(String name) {
        assertThat(validate(name))
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getMessage())
                            .isEqualTo(PATTERN_MESSAGE);
                    assertThat(violation.getPropertyPath()).hasToString("name");
                    assertThat(violation.getInvalidValue()).isEqualTo(name);
                });
    }

    @Test
    void exceedingCharacterLimit_violatesSize() {
        String classGroupNameEnding = "_2026_09";
        String classGroupNameTooLong = "A".repeat(256 - classGroupNameEnding.length()) + classGroupNameEnding;

        assertThat(validate(classGroupNameTooLong))
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getMessage())
                            .isEqualTo(CHARACTER_LIMIT_MESSAGE);
                    assertThat(violation.getPropertyPath()).hasToString("name");
                    assertThat(violation.getInvalidValue()).isEqualTo(classGroupNameTooLong);
                });
    }
}