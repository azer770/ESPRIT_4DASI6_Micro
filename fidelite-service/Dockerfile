# syntax=docker/dockerfile:1
# ---- Build stage ----
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
# Trust the Windows TLS inspection root used by this machine's network path.
COPY certs/host-tls-root.cer /tmp/host-tls-root.cer
RUN keytool -importcert -noprompt -trustcacerts \
    -alias host-tls-root \
    -file /tmp/host-tls-root.cer \
    -keystore "${JAVA_HOME}/lib/security/cacerts" \
    -storepass changeit \
    && rm /tmp/host-tls-root.cer
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn dependency:go-offline -B
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn package -DskipTests -B

# ---- Run stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
