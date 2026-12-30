# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=bind,target=/context,ro --mount=type=cache,target=/root/.m2 \
    if [ -f /context/certs/host-tls-root.cer ]; then keytool -importcert -noprompt -trustcacerts -alias host-tls-root -file /context/certs/host-tls-root.cer -keystore "${JAVA_HOME}/lib/security/cacerts" -storepass changeit; fi \
    && mvn -B -DskipTests package
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
