# Image de notification-service (docker compose la construit au premier lancement).

# Étape 1 : compilation avec Maven et le JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Les dépendances sont téléchargées une fois et gardées en cache tant que pom.xml ne change pas
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# Étape 2 : exécution avec le seul JRE 17 (image plus légère, sans Maven ni sources)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/notification-service-1.0.0.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
