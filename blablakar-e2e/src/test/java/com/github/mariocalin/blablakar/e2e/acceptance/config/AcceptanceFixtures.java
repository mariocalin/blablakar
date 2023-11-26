package com.github.mariocalin.blablakar.e2e.acceptance.config;

import java.util.Map;

public class AcceptanceFixtures {

    public static class UserFixture {

        public static final Map<String, String> EXISTING_USER_PARAMETERS = Map.of("username", "testuser",
                "password", "testpassword",
                "email", "testuser@email.com");

        public static final String EXISTING_USER_ID = "6ae6f2f1-9268-40f7-b328-00bcf46e6c99";
    }
}
