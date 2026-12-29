# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-21 AS build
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
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -DskipTests package \
    && find target -maxdepth 1 -type f -name '*.jar' ! -name '*original*' -exec cp {} /app/application.jar \;

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/application.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
