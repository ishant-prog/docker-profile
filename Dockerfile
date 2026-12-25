# ---------- Stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Stage 2: runtime image ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Profile baked into the image as a DEFAULT.  It can always be overridden at run time:
#   docker run -e SPRING_PROFILES_ACTIVE=prod ...
ARG APP_PROFILE=dev
ENV SPRING_PROFILES_ACTIVE=${APP_PROFILE}

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
