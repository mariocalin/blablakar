package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.EventHandler;
import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

/**
 * Creates a bean for each command, query and event handler, so that the buses can find them. The
 * handlers do not need any Spring annotation.
 */
@Configuration
@ComponentScan(
    basePackages = "com.github.mariocalin.blablakar.core",
    useDefaultFilters = false,
    includeFilters =
        @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = {CommandHandler.class, QueryHandler.class, EventHandler.class}))
public class HandlerConfig {}
