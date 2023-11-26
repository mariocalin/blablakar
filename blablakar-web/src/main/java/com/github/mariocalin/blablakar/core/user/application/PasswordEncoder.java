package com.github.mariocalin.blablakar.core.user.application;

import com.github.mariocalin.blablakar.core.user.domain.Password;

public interface PasswordEncoder {

    String encode(Password rawPassword);


}
