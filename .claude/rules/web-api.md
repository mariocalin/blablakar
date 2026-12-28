---
paths:
  - "blablakar-web/src/app/**/data/**"
  - "blablakar-web/src/app/core/**"
  - "blablakar-app/src/main/java/**/in/web/**"
  - "blablakar-app/src/main/java/**/shared/web/**"
---

# The API between the backend and the SPA

A change here can break the other side, and the compiler does not see it. Before you change it, read
[Type the API](../../docs/technical/web-client.md#type-the-api) and
[Handle the errors of the API](../../docs/technical/web-client.md#handle-the-errors-of-the-api).

## When you change a controller, a `*Request` or a `*Resource`

- Run `make openapi` to generate the client of the SPA again. Then look for the endpoint and the record in
  `blablakar-web/src/app`, and change the form and the tests in the same task.
- These changes break the clients: to remove or rename a field, to change its type, to make a field of a request
  required, or to make a rule stricter. To rename a value of a `*CommandHandlerError` enum also breaks them, because its
  name is the `type` of the error. They need `!` and a `BREAKING CHANGE:` footer in the commit.
- The OpenAPI document is generated from this code. Follow
  [Keep the OpenAPI document right](../../docs/technical/developer-guide.md#keep-the-openapi-document-right).
- Mark with `@Nullable` each component that can be missing, so that the client knows it.

## When you call the API from the SPA

- Use the services and the types of `blablakar-web/src/generated/api`, only from `data` and `core`. Do not write
  paths or types of the API by hand.
- Write one method for each endpoint in the service of `data`. Return the resource as it comes: what the page needs to
  show is a `computed()` of the page.
- Send only the fields of the request. Leave out an optional field that is empty, instead of sending `''`.
- Do not try a `POST` again automatically: it can create the item twice. Disable the button while it is sent.
- Do not write tokens, passwords or emails to the console.
