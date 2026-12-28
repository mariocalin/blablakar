# Deployment

[Documentation](../README.md) / Technical

How to publish a version of Blablakar as a Docker image, and what the image needs to run in Kubernetes. For the
properties, read [Configuration](configuration.md).

## The image

Each release publishes `ghcr.io/mariocalin/blablakar` in the registry of GitHub. It has the jar of the application, with
the API and the SPA, so each container serves both.

The [Dockerfile](../../Dockerfile) has three stages:

| Stage   | What it does                                                           |
|---------|------------------------------------------------------------------------|
| `web`   | Builds the SPA with Node                                               |
| `build` | Builds the jar with Maven, and separates the libraries from our code   |
| Last    | Copies the result on a JRE, without Maven, Node or the source code     |

The libraries have their own layer, so a new version with the same ones only downloads our code, which is less than
1 MB. The build does not run the tests: the release does it before.

The image works on `linux/amd64` and `linux/arm64`, and does not run as root. It works with a read-only file system if
`/tmp` is writable.

## Publish a version

The `pom.xml` always has the next version, such as `1.2.0-SNAPSHOT`, and the commits go to it. To publish it, run the
[Release](../../.github/workflows/release.yml) workflow on `main`, from the Actions tab of GitHub or with:

```shell
gh workflow run release.yml                      # the version of the pom.xml: 1.2.0
gh workflow run release.yml -f version=2.0.0     # another version
```

Choose another version when the changes need it: a new minor for a feature, or a new major for a change that breaks the
clients of the API. The workflow does this:

1. It checks the version, and runs the [Verify](../../README.md#continuous-integration) workflow.
2. It sets the version in every `pom.xml`, and adds the commits since the last tag to the
   [changelog](../../CHANGELOG.md).
3. It builds the image, tests it with `make e2e` and publishes it.
4. It pushes the commit of the version, its tag, such as `v1.2.0`, and a commit with the next snapshot, such as
   `1.2.1-SNAPSHOT`.
5. It creates the release in GitHub, with the same notes as the changelog.

If it fails before step 4, `main` does not change: fix the problem and run it again. It also fails if somebody pushes to
`main` while it runs. If only step 5 fails, the version is already published: create its release by hand with
`gh release create`.

`main` only accepts pull requests. The workflow can push to it because it uses a deploy key, which the rule of the
branch lets through. Its private key is in the secret `RELEASE_DEPLOY_KEY` of the repository. To replace it, create
another deploy key with write access, store its private key in the secret, and delete the old one.

The changelog has the breaking changes, `feat`, `fix`, `perf` and `build`. [cliff.toml](../../cliff.toml) sets its
format.

The image gets these tags:

| Version      | Tags of the image        |
|--------------|--------------------------|
| `1.2.0`      | `1.2.0`, `1.2`, `latest` |
| `1.3.0-rc.1` | `1.3.0-rc.1`             |

- In Kubernetes, use the full version, such as `1.2.0`. The other tags move, so two pods could run different versions.
- GitHub creates the image as private the first time. Make it public in the settings of the package, or give the
  cluster an `imagePullSecret`.

## Build the image on your machine

```shell
make image    # blablakar-app:local
make cloud    # build it and start it with its database, on http://localhost:8090
make e2e      # run the acceptance tests against it too
```

The first two commands only need Docker. `make e2e` also needs Maven and the JDK, which run the tests. Docker does not
use the `target` folders of your machine, so the first build takes longer: it downloads all the libraries.

[The local cloud](tracing.md#the-local-cloud) explains what it starts.

## Run it in Kubernetes

### What the image needs

| What            | Value                                                              |
|-----------------|--------------------------------------------------------------------|
| Port            | `8080`                                                             |
| Liveness probe  | `/livez`                                                           |
| Readiness probe | `/readyz`                                                          |
| Configuration   | The [required variables](configuration.md#start-without-a-profile) |
| Writable folder | `/tmp`                                                             |
| Database        | MariaDB 11.8                                                       |
| Email server    | Any SMTP server with TLS                                           |

- Keep `JWT_SECRET`, `SPRING_DATASOURCE_PASSWORD` and `SPRING_MAIL_PASSWORD` in a `Secret`. Every pod needs
  the same `JWT_SECRET`, or it rejects the tokens that the others sign.
- Do not set a profile. The keys of `local` and `acceptance` [are public](configuration.md#profiles).
- Set a limit of memory. The JVM uses up to 75% of it for its objects. To change it, set `JDK_JAVA_OPTIONS`.
- Add a `startupProbe`, so that a slow start or a long migration does not restart the pod.
- `/readyz` does not check the database or the email server. If it did, a short failure of one of them would take out
  every pod at once.

This is an example of a `Deployment`:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: blablakar
spec:
  replicas: 2
  selector:
    matchLabels: { app: blablakar }
  template:
    metadata:
      labels: { app: blablakar }
    spec:
      securityContext:
        runAsNonRoot: true
      containers:
        - name: blablakar
          image: ghcr.io/mariocalin/blablakar:1.2.0
          ports:
            - containerPort: 8080
          env:
            - name: SPRING_DATASOURCE_URL
              value: jdbc:mariadb://<host>:3306/<database>
            - name: SPRING_MAIL_HOST
              value: <host>
            - name: EMAIL_FROM
              value: <address>
          envFrom:
            - secretRef:
                # JWT_SECRET, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD, and SPRING_MAIL_USERNAME and
                # SPRING_MAIL_PASSWORD if the email server needs them
                name: blablakar
          startupProbe:
            httpGet: { path: /livez, port: 8080 }
            periodSeconds: 5
            failureThreshold: 60
          livenessProbe:
            httpGet: { path: /livez, port: 8080 }
          readinessProbe:
            httpGet: { path: /readyz, port: 8080 }
          resources:
            requests: { cpu: 250m, memory: 512Mi }
            limits: { memory: 768Mi }
          securityContext:
            allowPrivilegeEscalation: false
            readOnlyRootFilesystem: true
          volumeMounts:
            - name: tmp
              mountPath: /tmp
      volumes:
        - name: tmp
          emptyDir: {}
```

The memory and the CPU are a first value. Measure your own load before you trust them.

Put a `Service` in front of the pods, and an `Ingress` that sends every path to it. Set TLS in the `Ingress`: the
password and the token travel in the headers.

### Scale with more pods

You can have as many pods as you need, because the application keeps nothing between two requests:

- **Login**: the token has all that the API needs, so any pod can answer any request.
- **SPA**: it runs in the browser. Each pod only has a copy of its files, which are small.
- **Emails**: every pod looks for pending emails, but [two of them never claim the same
  one](notifications.md#emails-go-through-an-outbox).
- **Migrations**: Flyway uses a lock, so when several pods start at once, each migration runs only once.
- **Connections**: each pod opens up to 10 connections to the database, the default of Hikari. Check that
  `max_connections` of MariaDB is enough for all the pods.
- **Metrics**: they are in the memory of each pod, and only the pod itself [can read them](../../README.md#metrics).

While Kubernetes replaces the pods, the old version works with the new tables. A migration must not break it: to remove
or rename a column, first publish a version that does not use it, and remove it in the next one.

## Decisions

- **The API and the SPA are in the same image.** They have the same version and the same origin, so there is no CORS and
  nothing to coordinate. The price is that a change in the SPA also restarts the API. Use two images if one of them
  needs its own releases, or if a CDN serves the SPA.
- **The probes are on the port of the API**, not on the one of Actuator, which only listens inside the container and
  also has the metrics. Anybody can read them, but they only say whether the application is up.
