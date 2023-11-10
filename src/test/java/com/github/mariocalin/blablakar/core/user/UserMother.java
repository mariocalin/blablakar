package com.github.mariocalin.blablakar.core.user;

import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import com.github.mariocalin.blablakar.core.user.domain.*;

public class UserMother {

    public static User createUser() {
        return new User(new UserId(IdentifierProvider.provide()), Email.from("test@email.com"),
                Username.from("testuser"), Password.from("test"));
    }
}
