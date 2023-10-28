package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.lang.NonNull;

import java.util.Objects;

import static org.apache.commons.lang3.builder.ToStringStyle.JSON_STYLE;

public class User {

    private final UserId userId;

    private final Email email;

    private final Username userName;

    private final Password password;

    public User(@NonNull final UserId userId, @NonNull final Email email, @NonNull final Username userName, @NonNull final Password password) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.userName = Objects.requireNonNull(userName, "userName must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
    }

    public Identifier getUserId() {
        return userId;
    }

    public Email getEmail() {
        return email;
    }

    public Username getUserName() {
        return userName;
    }

    public Password getPassword() {
        return password;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final User user = (User) o;

        return new EqualsBuilder().append(userId, user.userId).append(email, user.email).append(userName, user.userName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(userId).append(email).append(userName).toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, JSON_STYLE)
                .append("userId", userId)
                .append("email", email)
                .append("userName", userName)
                .append("password", password)
                .toString();
    }
}

