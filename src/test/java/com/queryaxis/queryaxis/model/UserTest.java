package com.queryaxis.queryaxis.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void setEmail_normalizesEmailInMemory() {
        User user = new User();

        user.setEmail("  Alice.Smith@Acme.COM \n");

        assertThat(user.getEmail()).isEqualTo("alice.smith@acme.com");
    }

    @Test
    void setEmail_allowsNullWithoutThrowing() {
        User user = new User();

        user.setEmail(null);

        assertThat(user.getEmail()).isNull();
    }

    @Test
    void newUser_hasExpectedDefaultState() {
        User user = new User();

        assertThat(user.getStatus()).isEqualTo(UserStatus.PENDING);
        assertThat(user.isEmailVerified()).isFalse();
        assertThat(user.isMustChangePassword()).isFalse();
    }
}