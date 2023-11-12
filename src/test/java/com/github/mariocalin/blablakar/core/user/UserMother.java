package com.github.mariocalin.blablakar.core.user;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.*;

public class UserMother {

    public static User createUser() {
        return new User(new UserId(Identifier.provide()), Email.from("test@email.com"),
                Username.from("testuser"), Password.from("test"));
    }
}
