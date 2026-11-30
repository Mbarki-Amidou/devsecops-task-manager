# ----- Build stage -----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies separately from source for faster rebuilds
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B -DskipTests package

# ----- Run stage -----
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Run as non-root for better container security
RUN groupadd --system --gid 999 app && useradd --system --uid 999 --gid 999 app

COPY --from=build /app/target/taskboard-1.0.0.jar app.jar
RUN chown app:app app.jar

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]


#test