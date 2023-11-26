package com.github.mariocalin.blablakar.core.shared.web;

import java.time.LocalDateTime;

public record SimpleError(LocalDateTime timestamp, String reason) {
}
