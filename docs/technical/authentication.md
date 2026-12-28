# Authentication

[Documentation](../README.md) / Technical

How a user gets a token and how the API checks it on every request. For the rules that every endpoint must follow, read
[Check who owns the data](developer-guide.md#check-who-owns-the-data) in the developer guide.

A user sends their email and password to `POST /api/token` with HTTP Basic and gets a JWT. Then they send the JWT in the
`Authorization: Bearer` header of every other request. The API keeps no session: the signed token is enough to know who
the user is.

Spring Security does almost all the work, with its own parts: HTTP Basic for the login, the OAuth2 resource server to
check the token, and `NimbusJwtEncoder` and `NimbusJwtDecoder` to sign and read it. The code of Blablakar only issues
the token and reads the current user from it.

## Paths

| Path                                        | Authentication     | Checked by                              |
|---------------------------------------------|--------------------|-----------------------------------------|
| `POST /api/v1/user/register`                | None               | Nobody: it is public                    |
| `POST /api/token`                           | HTTP Basic         | `BasicAuthenticationFilter`             |
| Any other path of `/api/`                   | Bearer token (JWT) | `BearerTokenAuthenticationFilter`       |
| `GET /.well-known/oauth-protected-resource` | None               | `OAuth2ProtectedResourceMetadataFilter` |
| Any other `GET`, outside `/api/`            | None               | Nobody: it is the web client            |
| Any other method, outside `/api/`           | Denied             | `AuthorizationFilter`                   |

The web client is public because the browser loads it before the user logs in. [Web client](web-client.md) explains
how the application serves it.

Actuator is not in the table, because it is not on the port of the API. It has its own port, without a token, which only
listens on `127.0.0.1`. Do not move it to the port of the API: every `GET` outside `/api/` is public there.

`WebSecurityConfig` builds two filter chains. The first one only matches `/api/token`. The second one takes every other
request.

## Get a token

```mermaid
sequenceDiagram
    participant Client
    participant Basic as BasicAuthenticationFilter
    participant Users as UserSubjectDetails
    participant Controller as AuthController
    participant Tokens as TokenProvider

    Client->>Basic: POST /api/token<br/>Authorization: Basic base64(email:password)
    Basic->>Users: loadUserByUsername(email)
    Users-->>Basic: SpringUserSubject with the BCrypt hash
    Basic->>Basic: Compare the password with BCrypt
    alt Wrong email or password
        Basic-->>Client: 401, WWW-Authenticate: Basic realm="Blablakar"
    else Right email and password
        Basic->>Controller: The request, with the authenticated user
        Controller->>Tokens: generateToken(authentication)
        Tokens-->>Controller: Jwt signed with HS256
        Controller-->>Client: 200 with access_token, token_type and expires_in
    end
```

1. The client sends the email and password in the `Authorization: Basic` header. HTTP Basic calls the first one the
   username, so Spring Security passes the email to `loadUserByUsername`. The body is empty.
2. `UserSubjectDetails` loads the user from the user repository. An email that is not registered, or that breaks the
   rules of `Email`, throws `UsernameNotFoundException`. Spring Security answers both in the same way as a wrong
   password, so the response does not tell which emails are registered.
3. Spring Security compares the password with the BCrypt hash of the `PasswordEncoder` bean.
4. `AuthController` only gets authenticated users. It asks `TokenProvider` for a token.
5. `TokenProvider` signs a JWT with these claims:

   | Claim | Value                                                 |
   |-------|-------------------------------------------------------|
   | `sub` | The id of the user, not the email                     |
   | `iat` | The current time, from the `Clock` of the application |
   | `exp` | `iat` plus `jwt.expiration`                           |

6. The response follows [section 5.1 of RFC 6749](https://www.rfc-editor.org/rfc/rfc6749#section-5.1):

   ```json
   { "access_token": "eyJ...", "token_type": "Bearer", "expires_in": 3600 }
   ```

   Spring Security adds `Cache-Control: no-store` to every response, so clients and proxies do not keep the token.

Try it with the application running:

```shell
curl -X POST http://localhost:8080/api/token -u janedoe:12345ABCDE
```

## Call the API with the token

```mermaid
sequenceDiagram
    participant Client
    participant Bearer as BearerTokenAuthenticationFilter
    participant Decoder as JwtDecoder
    participant Controller as Any controller

    Client->>Bearer: GET /api/v1/user<br/>Authorization: Bearer eyJ...
    Bearer->>Decoder: decode(token)
    Decoder->>Decoder: Check the HS256 signature and the dates
    alt Token missing, badly signed or expired
        Bearer-->>Client: 401, WWW-Authenticate: Bearer error="invalid_token"
    else Valid token
        Bearer->>Controller: The request, with a JwtAuthenticationToken
        Controller->>Controller: currentUser() reads the UserId from sub
        Controller-->>Client: The response of the endpoint
    end
```

1. `BearerTokenAuthenticationFilter` reads the token from the `Authorization` header. It does not read tokens from the
   query string or the body.
2. The `JwtDecoder` of `JwtConfig` checks the signature with the key of `jwt.secret`. It only accepts HS256.
3. It checks `exp` and `nbf` with the `Clock` of the application, so tests can fix the time with `Clock.fixed`. Spring
   Security allows 60 seconds of clock skew.
4. Spring Security puts a `JwtAuthenticationToken` in the `SecurityContext`. Its name is the `sub` claim.
5. The controller calls `currentUser()` of `RestBaseController`, which turns that name into a `UserId`. Controllers
   never take the user from the request.

The request does not load the user from the repository: the token is enough.

## Responses when authentication fails

| Situation                                     | Status | `WWW-Authenticate` header                             |
|-----------------------------------------------|--------|-------------------------------------------------------|
| `POST /api/token`, wrong email or password    | `401`  | `Basic realm="Blablakar", charset="UTF-8"`            |
| `POST /api/token`, no credentials             | `401`  | `Basic realm="Blablakar", charset="UTF-8"`            |
| `POST /api/token`, the database is down       | `500`  | None                                                  |
| Another API path without a token              | `401`  | `Bearer resource_metadata="…"`                        |
| Another API path with an invalid token        | `401`  | `Bearer error="invalid_token", error_description="…"` |
| Another API path with HTTP Basic              | `401`  | `Bearer resource_metadata="…"`                        |
| An API path that does not exist, with a token | `404`  | None                                                  |
| An API path that does not exist, without one  | `401`  | `Bearer resource_metadata="…"`                        |

The `error_description` says what is wrong with the token, for example that it expired or that it is malformed. The
last row is a common trap: see [A 401 can hide a wrong path](developer-guide.md#a-401-can-hide-a-wrong-path).

When a login fails, `BasicAuthenticationFilter` answers through the error page of Spring Boot, at `/error`. That error
dispatch goes through the second filter chain, so `WebSecurityConfig` makes it public. Without that, the second chain
would answer with its own `401` and replace the `Basic` header with a `Bearer` one.

### Metadata of the API

Spring Security publishes the metadata of [RFC 9728](https://www.rfc-editor.org/rfc/rfc9728) at
`/.well-known/oauth-protected-resource`, and links it from the `WWW-Authenticate` header of each `401` of the API:

```json
{
  "resource": "http://localhost:8080",
  "bearer_methods_supported": ["header"],
  "tls_client_certificate_bound_access_tokens": false
}
```

By default Spring Security says that the tokens are bound to the TLS certificate of the client. `WebSecurityConfig`
sets it to `false`, because the tokens are only signed. There is no `authorization_servers` field: the API issues its
own tokens.

## Configuration

The key that signs the tokens and their lifetime are the properties `jwt.secret` and `jwt.expiration`. The
[configuration guide](configuration.md#tokens) explains them and how to set your own key.

`JwtProperties` validates them when the application starts:

- Without `jwt.secret`, the application does not start. Only the `local` and `acceptance` profiles have a key, and it
  is public in this repository.
- A key shorter than 256 bits also stops the start. Nimbus would only reject it when it signs the first token.

The application and every token use the same key. If you change it, every token issued before stops working.

## Decisions and limits

- **It is not an OAuth authorization server.** OAuth 2.1 has no grant that takes a password, and the old `password`
  grant is forbidden by [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700). The login follows the JWT login sample of
  Spring Security instead, and only the response has the OAuth format. The web client uses this login too: it is part
  of Blablakar, so no other application sees the password. If the API gets clients of other companies, the next step is
  Spring Authorization Server with the authorization code flow and PKCE.
- **A token stays valid until it expires.** There is no logout and no list of revoked tokens. A user who changes their
  password, or is deleted, keeps access for up to `jwt.expiration`. Blablakar has neither feature yet.
- **There are no refresh tokens.** When the token expires, the client logs in again.
- **One shared key signs and checks.** HS256 is enough while the same application issues and checks the tokens. If
  another service has to check them, move to RS256 or ES256, so that it only needs the public key.
- **Tokens have no roles or scopes.** Every authenticated user can call every endpoint. Each query checks that the user
  owns the data, as [Check who owns the data](developer-guide.md#check-who-owns-the-data) explains.
- **A failure of the repository during the login is a `500`.** By default, `BasicAuthenticationFilter` answers any error
  as wrong credentials. `LoginEntryPoint` tells them apart, so that a user does not think that the password is wrong
  when the database is down.
- **`UserSubjectDetails` reads the repository of the user feature directly**, not through the `QueryBus`. It is
  security configuration, not a feature adapter.
- **Passwords can have up to 72 bytes**, the limit of BCrypt. `PlainPassword` checks it, and
  `RegisterUserRequest` reuses that rule with `@ValidPassword`.

## Where the code is

All the classes are in `blablakar-app`. `blablakar-core` knows nothing about authentication: it only defines the port
`PasswordEncoder` and the type `UserId`.

| Class                              | Package             | What it does                                            |
|------------------------------------|---------------------|---------------------------------------------------------|
| `WebSecurityConfig`                | `config`            | The two filter chains, BCrypt, the RFC 9728 metadata    |
| `JwtConfig`                        | `config.jwt`        | The `JwtEncoder`, the `JwtDecoder`, the `TokenProvider` |
| `JwtProperties`                    | `config.jwt`        | `jwt.secret` and `jwt.expiration`, checked at start     |
| `UserSubjectDetails`               | `config.security`   | Loads the user by email for the login                   |
| `LoginEntryPoint`                  | `config.security`   | Answers the logins that fail: `401` or `500`            |
| `SpringUserSubject`                | `shared.security`   | The user of the login, with its id                      |
| `TokenProvider`                    | `auth.in.jwt`       | Signs the token of a user who logged in                 |
| `AuthController`                   | `auth.in.web.v1`    | `POST /api/token`                                       |
| `AccessTokenResource`              | `auth.in.web.v1`    | The response of `POST /api/token`                       |
| `RestBaseController.currentUser()` | `shared.web`        | The `UserId` of the token, for the controllers          |
| `SpringPasswordEncoder`            | `user.out.security` | Hashes the password at registration with BCrypt         |

## Tests

| What                                                | Test                                                   |
|-----------------------------------------------------|--------------------------------------------------------|
| Signature, subject, expiration and algorithm        | `TokenProviderTest`, with the real encoder and decoder |
| The application does not start without a valid key  | `JwtConfigTest`                                        |
| A text that is not an email is not found            | `UserSubjectDetailsTest`                               |
| The response of `POST /api/token`                       | `AuthControllerTest`                                   |
| The metadata of RFC 9728                            | `WebSecurityConfigTest`                                |
| Login, wrong credentials, missing and forged tokens | `log_in.feature` in `blablakar-acceptance`             |

Controller tests do not load the security configuration, so only the acceptance tests check the `401` responses
end to end.
