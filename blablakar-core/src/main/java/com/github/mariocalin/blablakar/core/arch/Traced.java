package com.github.mariocalin.blablakar.core.arch;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A component of a command, or of its value, that the traces can show. The others are never shown,
 * so do not use it in personal data or secrets, such as an email or a password.
 */
@Target(ElementType.RECORD_COMPONENT)
@Retention(RetentionPolicy.RUNTIME)
public @interface Traced {}
