# === Build stage ===
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom and download dependencies
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Copy source and build jar
COPY src ./src
RUN mvn -q package -DskipTests

# === Run stage ===
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy jar from build stage (update jar name if different)
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8000
ENTRYPOINT ["java","-jar","/app/app.jar"]
