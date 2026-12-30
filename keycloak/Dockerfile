FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . /app
RUN if [ -f certs/host-tls-root.cer ]; then keytool -importcert -noprompt -trustcacerts \
    -alias host-tls-root -file certs/host-tls-root.cer \
    -keystore "${JAVA_HOME}/lib/security/cacerts" -storepass changeit; fi
RUN mvn -B -f role-listener/pom.xml -DskipTests package

FROM quay.io/keycloak/keycloak:26.0
COPY --from=build /app/role-listener/target/role-listener-1.0.0.jar /opt/keycloak/providers/role-listener.jar
RUN /opt/keycloak/bin/kc.sh build
