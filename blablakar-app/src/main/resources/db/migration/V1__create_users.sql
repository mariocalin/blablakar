-- The collation compares the exact text: 'Jane', 'jane' and 'jane ' are different usernames, as in the domain.
CREATE TABLE users (
    id       UUID         NOT NULL,
    email    VARCHAR(320) NOT NULL,
    username VARCHAR(24)  NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_username UNIQUE (username)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_nopad_bin;
