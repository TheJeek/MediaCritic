# Author: Jonas Lanz
# Dockerfile for tmdb-integration-service

FROM ubuntu:latest

# Use an OpenJDK image
FROM eclipse-temurin:24-jdk-alpine

# Set working directory inside the container
WORKDIR /app

# Copy the built JAR from the Maven target folder
COPY target/tmdb-integration-service-0.1.jar /app/tmdb-integration-service.jar

# Expose the port the tmdb backend runs on
EXPOSE 8001

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/tmdb-integration-service.jar"]