package com.github.mariocalin.blablakar.app.shared.web;

import java.time.OffsetDateTime;

public record SimpleError(OffsetDateTime timestamp, String reason) {}
