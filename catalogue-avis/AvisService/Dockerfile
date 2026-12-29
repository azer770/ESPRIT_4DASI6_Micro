FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
# Certificat d'inspection TLS local : importé seulement s'il est présent
RUN if [ -f certs/host-tls-root.cer ]; then keytool -importcert -noprompt -trustcacerts \
    -alias host-tls-root -file certs/host-tls-root.cer \
    -keystore "${JAVA_HOME}/lib/security/cacerts" -storepass changeit; fi
RUN mvn -B -DskipTests package \
    && find target -maxdepth 1 -type f -name '*.jar' ! -name '*original*' -exec cp {} /app/application.jar \;

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/application.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
