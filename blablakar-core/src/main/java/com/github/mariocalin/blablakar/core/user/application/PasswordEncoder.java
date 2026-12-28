package com.github.mariocalin.blablakar.core.user.application;

import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;

public interface PasswordEncoder {

  HashedPassword encode(PlainPassword rawPassword);
}
