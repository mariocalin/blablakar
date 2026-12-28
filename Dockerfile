# syntax=docker/dockerfile:1

# The image of the application: the API and the SPA. It builds both, so it only needs Docker. It does not run the tests.
# The first two stages always run on the processor of the machine that builds, because their result works on any other.
# The last one runs no command, so the image can be built for other processors without emulating them

# The same version as blablakar-web/.nvmrc
FROM --platform=$BUILDPLATFORM node:26.15.1-slim AS web
WORKDIR /build/blablakar-web

# The packages are only installed again when they change
COPY blablakar-web/package.json blablakar-web/package-lock.json blablakar-web/.npmrc ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund

COPY blablakar-web ./
RUN npm run build


FROM --platform=$BUILDPLATFORM maven:3.10.3-eclipse-temurin-27 AS build
WORKDIR /build

COPY . .
COPY --from=web /build/blablakar-web/target/classes blablakar-web/target/classes
# 'exec.skip' skips npm, because the SPA is already built
RUN --mount=type=cache,target=/root/.m2 \
    mvn --batch-mode --no-transfer-progress package -pl blablakar-app -am -DskipTests -Dexec.skip

# One folder for each layer, so that the libraries are not in the same one as our code
RUN cp blablakar-app/target/blablakar-app.jar blablakar.jar \
    && java -Djarmode=tools -jar blablakar.jar extract --layers --destination layers


FROM eclipse-temurin:27-jre
WORKDIR /app

# From the layer that changes the least to the one that changes the most
COPY --from=build /build/layers/dependencies/ ./
COPY --from=build /build/layers/spring-boot-loader/ ./
COPY --from=build /build/layers/snapshot-dependencies/ ./
COPY --from=build /build/layers/application/ ./

# The JVM only uses a quarter of the memory of the container by default
ENV JDK_JAVA_OPTIONS="-XX:MaxRAMPercentage=75"

# A number, because Kubernetes cannot check with 'runAsNonRoot' that a name is not root
USER 10001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/blablakar.jar"]
