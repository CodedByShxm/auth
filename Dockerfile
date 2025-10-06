# Use a slim, modern JDK base image
FROM eclipse-temurin:21-jdk-alpine AS build

# Set work directory
WORKDIR /app

# Copy Maven wrapper & pom first (for build cache)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Pre-fetch dependencies
RUN ./mvnw dependency:go-offline

# Copy the rest of the source
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the fat jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port (match your server.port in application.yml)
EXPOSE 8080

# Start the Spring Boot app
ENTRYPOINT ["java","-jar","app.jar"]
