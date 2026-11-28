# Author: Jonas Lanz
# Dockerfile for movie-data-service

FROM ubuntu:latest

# Use an OpenJDK image
FROM eclipse-temurin:24-jdk-alpine

# Set working directory inside the container
WORKDIR /app

# Copy the built JAR from the Maven target folder
COPY target/movie-data-service-0.1.jar /app/movie-data-service.jar

# Expose the port the movie-data-service runs on
EXPOSE 8080

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/movie-data-service.jar"]
