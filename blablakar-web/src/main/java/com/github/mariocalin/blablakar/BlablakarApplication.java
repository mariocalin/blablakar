package com.github.mariocalin.blablakar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@SpringBootApplication
@EnableJdbcRepositories(basePackages = {"com.github.mariocalin.blablakar"})
public class BlablakarApplication {

    public static void main(final String[] args) {
        SpringApplication.run(BlablakarApplication.class, args);
    }

}
