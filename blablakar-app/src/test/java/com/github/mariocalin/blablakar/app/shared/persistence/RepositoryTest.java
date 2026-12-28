package com.github.mariocalin.blablakar.app.shared.persistence;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;

/**
 * A test of a repository against a real MariaDB, with the migrations of Flyway. It needs Docker. Each
 * test is rolled back. Import the repository that you test.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataJdbcTest
@Import(MariaDbTestConfiguration.class)
public @interface RepositoryTest {}
