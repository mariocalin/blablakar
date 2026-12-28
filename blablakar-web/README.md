# blablakar-web

[Documentation](../docs/README.md) / Modules

The web client of Blablakar: a single-page application in Angular. Maven builds it, and
[blablakar-app](../blablakar-app/README.md) serves it at `http://localhost:8080/`, next to the API.

For the setup and the commands, read the [README](../README.md). For the structure of the code, its rules and its traps,
read the [web client guide](../docs/technical/web-client.md).

## How Maven builds it

The module is a Maven module of type `jar`. The `exec-maven-plugin` runs the `npm` of your system in three phases:

| Maven phase          | Command         | What it does                                            |
| -------------------- | --------------- | ------------------------------------------------------- |
| `generate-resources` | `npm ci`        | Installs the exact packages of `package-lock.json`      |
| `compile`            | `npm run build` | Builds the SPA into `target/classes/META-INF/resources` |
| `test`               | `npm test`      | Runs the unit tests with Vitest                         |

`-DskipTests` skips the tests of every module, and `-Dweb.skipTests` only the ones of this module.

The jar of the module therefore only has the built files. `blablakar-app` depends on it, and Spring Boot serves the
files of `META-INF/resources` from the classpath, with `SpaConfig`. The
[web client guide](../docs/technical/web-client.md#how-the-spa-and-the-api-fit-together) explains how.

Maven does not generate the client of the API in the build. `make openapi` does it, as
[Type the API](../docs/technical/web-client.md#type-the-api) explains.

## Node version

You need **Node 26.15.1** or newer. `.nvmrc` has the version, so `nvm use` selects it. The [Dockerfile](../Dockerfile)
has it too, so change both. `package.json` sets it in `engines`, and `.npmrc` sets `engine-strict`, so `npm ci` and the
Maven build fail with `EBADENGINE` on an older Node.

## Work on the SPA

To see your changes without building the jar, start the development server of Angular in this folder:

```shell
npm start
```

It listens on `http://localhost:4200` and reloads the page when you save a file. `proxy.conf.json` sends the requests to
`/api` to the API, so start it first with `make run` in the root of the repository. To use breakpoints, read
[Debug in VS Code](../README.md#debug-in-vs-code).

`make format` and `make lint` run Prettier on this module, with the rules of `.prettierrc`. They install the packages
first if `node_modules` is missing or older than `package-lock.json`.
