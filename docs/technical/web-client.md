# Web client

[Documentation](../README.md) / Technical

How the single-page application (SPA) of `blablakar-web` is organized, the rules that its code follows and the traps of
serving it from Spring Boot. For how Maven builds it and which Node version you need, read the
[blablakar-web README](../../blablakar-web/README.md). For the rules of the Java code, read the
[developer guide](developer-guide.md).

With the SPA, a user can register, log in, add vehicles and publish trips. The other screens wait for their endpoints:
[Project status](../functional/project-status.md) says which ones are pending. The API can already request a seat, but
it has no screen, because the user cannot search for a trip or see it yet.

## How the SPA and the API fit together

The SPA and the API are in the same jar and have the same origin, so the browser needs no CORS to call the API. The
`/api` prefix separates them: every path of the API starts with `/api/`, and every other path is the SPA.

```mermaid
flowchart LR
    Browser -->|"GET /api/..., POST /api/..."| Api["Security filter chains<br/>and controllers"]
    Browser -->|"GET of any other path"| Spa["SpaConfig"]
    Spa -->|"The path is a file"| File["The file of the build"]
    Spa -->|"The path is a route"| Index["index.html"]
```

1. The browser loads `index.html` and the JavaScript without a token. `WebSecurityConfig` makes every `GET` outside
   `/api/` public, and denies the other methods.
2. `SpaConfig` serves the files of the build from `META-INF/resources`. A path that is not a file, such as `/trips/1`,
   is a route of Angular, so it gets `index.html`, and Angular shows the route. This is why a reload or a link to a
   route works.
3. The user logs in, and the SPA gets a token from `POST /api/token`, as [Authentication](authentication.md) explains.
4. The SPA sends the token in the `Authorization` header of every request to `/api/`.

A path of `/api/` never gets `index.html`, and neither does a missing file, such as `/logo.svg`: a route of Angular has
no dot in its last segment. Both get a `404`, or a `401` without a token.

The build adds a hash of the content to the name of each script and style, such as `main-XQ6V23NP.js`. `SpaConfig` tells
the browser to keep them for a year, because a new version has other names. The browser asks for `index.html` every
time, so it always finds the last version. The server compresses these files, but not the answers of the API.

The SPA is a client of the API like any other. It has no shortcut to the data, and the API checks every rule again.

## Angular for Spring developers

Angular and Spring share many ideas. This table helps you find the Angular piece for each thing that you know:

| Spring                              | Angular                                                             |
|-------------------------------------|---------------------------------------------------------------------|
| A bean, such as a `@Service`        | A class with `@Service()`, from `@angular/core`                     |
| Injection in the constructor        | `inject()` in a field: `private readonly http = inject(HttpClient)` |
| A `@Configuration` class            | The `providers` of `app.config.ts`                                  |
| A `@RequestMapping` of a controller | A route in a `*.routes.ts` file                                     |
| A filter of the security chain      | An HTTP interceptor                                                 |
| `authorizeHttpRequests` rules       | A route guard                                                       |
| A `*Request` record with `@Valid`   | A signal form with validators                                       |
| A `*Resource` record                | A TypeScript `interface` of the response                            |

## Structure

Organize the code by feature, as in the backend. Each feature of the API has a folder with the same name:

```text
src/generated/api/          The client of the API. OpenAPI Generator writes it: do not edit it
src/app/
├── core/                   Used by the whole application, created once
│   ├── api/                The errors of the API, as messages for the user
│   └── auth/               The token, the login, the interceptor and the guards
├── shared/                 Components, validators and icons that more than one feature uses
├── home/                   The first page, and the page of a route that does not exist
├── vehicle/                One folder for each feature: user, vehicle, trip
│   ├── data/               vehicle-api.ts, which calls the generated client
│   ├── pages/              The components that a route shows
│   ├── components/         The components that only the pages of this feature use
│   └── vehicle.routes.ts   The routes of the feature, loaded with loadChildren
├── app.config.ts
└── app.routes.ts
src/styles.scss             The theme of Angular Material and the styles of every form
src/testing/                Helpers of the tests
```

- `data` is the adapter to the API, like `out` in the backend. Only the classes of `data` use the
  [generated client](#type-the-api).
- `pages` and `components` show the data and send the actions of the user, like `in` in the backend.
- A feature does not import the `pages` or `components` of another feature. If two features need the same component,
  move it to `shared`. A feature can use the `data` of another one, as the backend features use the queries of others.
- Each feature loads its routes with `loadChildren` in `app.routes.ts`, so its code is only downloaded when the user
  opens it.

Nothing checks these rules yet, as `ArchitectureTest` does in the backend. Keep them in the review.

## Design rules

### Write components with signals

- Components are standalone, which is the default in Angular 22. Do not add `NgModule` classes.
- Keep the state of a component in signals: `signal()`, `computed()` and the `input()` and `output()` functions.
- The application has no `zone.js`. Angular only updates the view when a signal changes, an event of the template
  fires or an `async` pipe gets a value. If you change a plain field in a callback, such as the response of a request,
  the page does not show it.
- Inject with `inject()`, not with constructor parameters.

### Use Angular Material and its theme

- Use the components of Angular Material before you write your own.
- `styles.scss` sets the theme. In the styles of a component, use its variables, such as `--mat-sys-primary`, or the
  `--app-*` ones of the brand, never a color. The only exceptions are the
  [drawings](#draw-with-svg-and-move-only-a-little).
- The icons are in `shared/icons.ts`, and `<mat-icon svgIcon="car" />` shows one. Add there the ones that you need, so
  that the browser does not download a font from another origin.
- Add `provideFormFields()` to the routes of a feature with forms. In `app.config.ts`, it would add the code of the
  forms to the first download.

### Draw with SVG, and move only a little

- The pictures are SVG drawings in the template of a component, such as `Landscape`, so they need no download and use the
  colors of the brand. A drawing can also have colors of its own, such as the yellow of the sun.
- Give each form the class `form-layout`, with a picture in `side` next to it. If the picture can show what the user
  writes, do that: `VehicleCard` draws the license plate and the seats, and `RouteMap` the route.
- A phone hides the `side`, unless it is also a `banner`. Never put there something that the user needs.
- Start each field with an icon: `<mat-icon matIconPrefix svgIcon="mail" />`.
- Animate with CSS, not with SVG animations or JavaScript. `styles.scss` turns off all the CSS animations for the users
  who ask their system for less movement, so each drawing must also look right without them.

### Type the API

The Spring controllers, with their `*Request` and `*Resource` records, are the contract. The API publishes it in the
OpenAPI document of `/api/openapi`, which is generated from them. `make openapi` writes the document to
`blablakar-app/target/openapi.json`, without a database, and generates the client of `src/generated/api` from it: a
service for each tag, such as `VehiclesService`, and an interface for each record, such as `VehicleResource`.

- Run `make openapi` after each change in the API, and commit the generated files with it. They are in Git so that the
  SPA builds without the backend. The [Verify workflow](../../README.md#continuous-integration) fails if they are not
  up to date.
- Never edit a generated file: change the Java record and generate it again. Do not write types of the API by hand.
- Only `data` and `core` import the generated files, from the file that has the class. The exception is `app.config.ts`,
  where `provideApi('')` makes the client use relative paths. Without it, the client calls `http://localhost`.
- The configuration of the generator is in the `pom.xml` of `blablakar-web`.
- If the document is wrong or misses something, fix the Java code, as
  [Keep the OpenAPI document right](developer-guide.md#keep-the-openapi-document-right) explains.
- TypeScript 6 is strict by default. Do not turn it off, and do not use `any`. NullAway in the backend and strict null
  checks here play the same role.
- Keep the ids as `string`. Do not build or parse them in the SPA.

### Use UTC and send the offset

The API needs dates with an offset and answers in UTC, as the [README](../../README.md#api) explains. Send dates with
`Date.toISOString()`, which writes them in UTC with a `Z`. Keep the dates of the responses as they come, and turn them
into the time of the user only in the template, with the `date` pipe.

A date without time, such as the `registrationDate` of a vehicle, is a `LocalDate` in the backend. Send the text of the
`<input type="date">`, such as `2020-05-01`, as it is. `toISOString()` would add a time, and could change the day.

### Handle the errors of the API

The API answers errors with the body that the [README](../../README.md#api) shows.

| Status | What the SPA does                                                                    |
|--------|--------------------------------------------------------------------------------------|
| `400`  | Shows the `error` of each field next to its input, and the `reason` if it is empty   |
| `401`  | Forgets the token and opens the login page                                           |
| `404`  | Shows that the item does not exist                                                   |
| `500`  | Shows a general message. The details are in the log of the API                       |

Handle `401` once, in the interceptor of `core/auth`, not in each component. The exception is `POST /api/token`: its
`401` means that the email or the password is wrong, so the login page shows it.

- The keys of `error` are the paths of the fields, such as `username` or `origin.latitude`.
- A business error, such as a license plate that another vehicle uses, has an empty `error`. Its `type` says which one
  it is, such as `LICENSE_PLATE_ALREADY_EXISTS`. Compare the `type`, never the text of the `reason`, which can change.
- A `404` of an item has the `type` `NOT_FOUND`, for a vehicle that the user does not have and for a trip that does not
  exist. The same `type` is for every item, because the page knows which one it asked for.
- A `401` has no body in the format of the other errors.
- `toApiFailure` turns an error into messages, and `toFieldErrors` gives the form the ones of its fields.
- Keep the message of the whole form in a signal of the page, not in the errors of the form. A form with an error is
  not valid, so the user could not send it again without a change.
- When there is no connection, `HttpErrorResponse` has the status `0`. Say so, and let the user try again.

### Validate in the form, decide in the API

Copy the rules of each `*Request` record to the validators of its form, such as the 5 to 24 characters of the username,
so the user sees the error before sending. The API stays the source of truth: when a rule changes, change the request
and the form, and keep the `400` handling for the rules that only the API can check, such as a license plate that
another vehicle uses.

### Keep the token in one place

- Only `core/auth` reads and writes the token. Components ask it whether the user is logged in.
- The interceptor adds the token only to requests to `/api/`. It never sends it to other origins, and it does not
  replace the `Authorization: Basic` header of `POST /api/token`.
- `btoa` fails with characters that are not Latin-1. Turn the email and the password into UTF-8 bytes with `TextEncoder`
  before you encode them.
- The token is in the `sessionStorage`, so it lasts until the user closes the tab.
- The token is not refreshed. When it expires, the API answers `401`, and the user logs in again.

## Temporary solutions

- **The vehicles of the user**: the API cannot list them (`VEH-4.1`), so `KnownVehicles` keeps in the `localStorage` the
  ids of the ones created in the browser, and `VehicleApi.findMine` asks for each one. When the API has the list, delete
  `KnownVehicles` and the note of the vehicles page.
- **The places of a trip**: the API needs coordinates, so the user chooses from the cities of `trip/data/cities.ts`.

## Traps

### A route of Angular cannot start with `api` or have a dot

`SpaConfig` decides by the path whether a request is a route of the SPA. A route whose first segment is `api`, such as
`/api-docs`, or whose last segment has a dot, such as `/users/jane.doe`, gets a `404` when the user reloads it. Put
values with dots in the query string, or choose another path.

### The build deletes its output folder

`ng build` empties `target/classes/META-INF/resources` before it writes. Do not put other resources of the module in
that folder.

### The development server needs the API running

`npm start` serves the SPA on `http://localhost:4200`, and `proxy.conf.json` sends the requests to `/api` to
`http://localhost:8080`. Start the API with `make run` first, or every request of the SPA to the API fails.

Call the API with relative paths, such as `/api/v1/user`, never with `http://localhost:8080`. The browser would then
call another origin, and the API does not allow CORS. Do not enable it for this: the proxy and the same jar make it
unnecessary.

### The lock file decides the packages

Maven runs `npm ci`, which installs exactly what `package-lock.json` says and fails if it does not match `package.json`.
When you add or upgrade a package, run `npm install` and commit both files. Ask before you add a package, as for any
other dependency.

### Maven does not check the style of the SPA

`mvn spotless:check` only checks the Java code. Prettier checks the SPA. `make lint-web` runs it, and
`make format-web` fixes the style. `make lint` and `make format` do the same for the Java code too.

## Tests

| What you want to check              | Where                                | How                              |
|-------------------------------------|--------------------------------------|----------------------------------|
| What a component shows and sends    | `*.spec.ts` next to the component    | `TestBed`, with mocks for `data` |
| The requests of a service of `data` | `*.spec.ts` next to the service      | `HttpTestingController`          |
| A business rule seen by the user    | `.feature` in `blablakar-acceptance` | Through the API, as today        |

- The tests run with Vitest in jsdom, not in a real browser. `describe`, `it` and `expect` are global.
- `npm test` runs them once. `npx ng test` keeps them running and runs them again when you save a file.
- A test can take 20 seconds, set in `vitest.config.mts`. The first one of each file is slow on a busy computer,
  because it also prepares Angular and Material.
- The acceptance tests do not open the SPA. They check the rules through the API, which the SPA uses.

## Checklist for a new screen

- [ ] The page, its components and its service are in the folder of the feature.
- [ ] The service of `data` uses the generated client, and it is up to date, as [Type the API](#type-the-api) explains.
- [ ] The form has the validators of the request, and shows the `400` errors of each field.
- [ ] The state of the page is in signals.
- [ ] The route loads with `loadChildren`, does not start with `api` and has no dot.
- [ ] There are tests for the page and for the service.
- [ ] `make check` passes.
