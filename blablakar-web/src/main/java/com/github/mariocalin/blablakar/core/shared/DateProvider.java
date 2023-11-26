package com.github.mariocalin.blablakar.core.shared;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DateProvider {

    public LocalDate now() {
        return LocalDate.now();
    }

    public LocalDateTime timeNow() {
        return LocalDateTime.now();
    }

}
