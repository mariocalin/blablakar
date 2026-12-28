package com.github.mariocalin.blablakar.app.shared.web;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Documents the {@code 404} of an endpoint that throws {@link NotFoundException}. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
    responseCode = "404",
    description = "It does not exist, or the user cannot see it",
    content = @Content(schema = @Schema(implementation = ApiError.class)))
public @interface NotFoundResponse {}
