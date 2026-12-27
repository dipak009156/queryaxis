package com.queryaxis.queryaxis.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;

@Component
public class OrganizationCodeGenerator {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int RANDOM_SUFFIX_LENGTH = 6;
    private static final int MAX_PREFIX_LENGTH = 4;
    private static final String DEFAULT_PREFIX = "ORG";

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate(String organizationName) {
        String prefix = extractPrefix(organizationName);
        String suffix = generateRandomSuffix();
        return prefix + "-" + suffix;
    }

    String extractPrefix(String organizationName) {
        if (organizationName == null || organizationName.isBlank()) {
            return DEFAULT_PREFIX;
        }


        String[] words = organizationName
                .trim()
                .toUpperCase(Locale.ROOT)
                .split("[^A-Z0-9]+");

        StringBuilder prefix = new StringBuilder();

        if (words.length == 1) {
            String word = words[0];
            if (!word.isEmpty()) {
                prefix.append(word, 0, Math.min(MAX_PREFIX_LENGTH, word.length()));
            }
        } else {
            for (String word : words) {
                if (word.isEmpty()) {
                    continue;
                }
                prefix.append(word.charAt(0));
                if (prefix.length() == MAX_PREFIX_LENGTH) {
                    break;
                }
            }
        }

        return prefix.isEmpty() ? DEFAULT_PREFIX : prefix.toString();
    }

    private String generateRandomSuffix() {
        StringBuilder suffix = new StringBuilder(RANDOM_SUFFIX_LENGTH);
        for (int i = 0; i < RANDOM_SUFFIX_LENGTH; i++) {
            int index = secureRandom.nextInt(ALPHABET.length());
            suffix.append(ALPHABET.charAt(index));
        }
        return suffix.toString();
    }
}