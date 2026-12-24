# Étape 1 : construire le JAR avec Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp package -DskipTests

# Étape 2 : image d'exécution légère, sans Maven ni JDK complet
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/roombook-api-*.jar app.jar
RUN useradd --create-home appuser
USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]
