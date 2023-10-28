package com.github.mariocalin.blablakar.core.shared.web;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(LocalDateTime timestamp, String type, Map<String, String> error) {

}
