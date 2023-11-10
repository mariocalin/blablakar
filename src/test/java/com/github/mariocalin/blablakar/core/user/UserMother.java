package com.github.mariocalin.blablakar.core.user;

import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import com.github.mariocalin.blablakar.core.user.domain.*;

public class UserMother {

    public static User createUser() {
        return new User(UserId.from(IdentifierProvider.provide().toString()), Email.from("test@email.com"),
                Username.from("testuser"), Password.from("test"));
    }
}
