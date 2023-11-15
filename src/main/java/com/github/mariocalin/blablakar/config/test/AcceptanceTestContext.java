package com.github.mariocalin.blablakar.config.test;

import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import static com.github.mariocalin.blablakar.config.test.AcceptanceFixtures.UserFixture.EXISTING_USER_ID;
import static com.github.mariocalin.blablakar.config.test.AcceptanceFixtures.UserFixture.EXISTING_USER_PARAMETERS;

@Component
@Profile("acceptance")
public class AcceptanceTestContext implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AcceptanceTestContext.class);
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AcceptanceTestContext(final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(final ApplicationArguments args) {
        log.info("Running acceptance context initial load");

        final var username = EXISTING_USER_PARAMETERS.get("username");
        final var password = passwordEncoder.encode(Password.from(EXISTING_USER_PARAMETERS.get("password")));
        final var email = EXISTING_USER_PARAMETERS.get("email");

        final var user = new User(EXISTING_USER_ID, Email.from(email), Username.from(username), Password.from(password));
        this.userRepository.create(user);
    }
}
