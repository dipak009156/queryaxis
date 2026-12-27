package com.queryaxis.queryaxis.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OrganizationCodeGeneratorTest {

    private final OrganizationCodeGenerator generator = new OrganizationCodeGenerator();

    @ParameterizedTest
    @CsvSource({
            "Mountain View University, MVU",
            "North South East West Institute, NSEW",
            "Acme Corp, AC",
            "Acme, ACME",
            "QueryAxis, QUER",
            "X, X"
    })
    void extractPrefix_returnsExpectedPrefix(String organizationName, String expectedPrefix) {
        assertThat(generator.extractPrefix(organizationName)).isEqualTo(expectedPrefix);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "---", "!!!"})
    void extractPrefix_returnsDefaultPrefixWhenBlankOrNonAlphanumeric(String organizationName) {
        assertThat(generator.extractPrefix(organizationName)).isEqualTo("ORG");
    }

    @Test
    void generate_returnsPrefixAndSixUppercaseAlphanumericCharacters() {
        String code = generator.generate("Mountain View University");

        assertThat(code)
                .startsWith("MVU-")
                .matches("^MVU-[A-Z0-9]{6}$");
    }

    @Test
    void generate_producesDistinctCodesAcrossCalls() {
        Set<String> generated = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            generated.add(generator.generate("QueryAxis"));
        }

        assertThat(generated.size()).isGreaterThan(1);
    }
}