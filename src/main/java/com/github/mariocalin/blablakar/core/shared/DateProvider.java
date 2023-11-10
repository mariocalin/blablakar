package com.github.mariocalin.blablakar.core.shared;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DateProvider {

    public LocalDate now() {
        return LocalDate.now();
    }

}
