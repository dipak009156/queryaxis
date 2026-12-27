package com.queryaxis.queryaxis.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class EmailNormalizerTest {

    @ParameterizedTest
    @CsvSource({
            "Alice.Smith@Example.COM, alice.smith@example.com",
            "'  alice@example.com  ', alice@example.com",
            "j.doe+admin@company.io, j.doe+admin@company.io",
            "'   ', ''"
    })
    void normalize_trimsAndLowercasesEmail(String input, String expected) {
        assertThat(EmailNormalizer.normalize(input)).isEqualTo(expected);
    }

    @Test
    void normalize_stripsUnicodeWhitespace() {
        String input = "\u2003User@Domain.COM\n";
        assertThat(EmailNormalizer.normalize(input)).isEqualTo("user@domain.com");
    }

    @Test
    void normalize_returnsNullForNullInput() {
        assertThat(EmailNormalizer.normalize(null)).isNull();
    }
}