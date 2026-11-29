#!/bin/bash

echo "Stopping services..."
docker-compose down

echo "Cleaning and rebuilding movie-data-service..."
cd movie-data-service
mvn clean package # -DskipTests
cd ..

echo "Cleaning and rebuilding tmdb-integration-service..."
cd tmdb-integration-service
mvn clean package # -DskipTests
cd ..

echo "Ensuring database is running..."
docker-compose up -d postgresdb

echo "Waiting for database to be ready..."
sleep 5

echo "Restarting services..."
docker-compose up --build -d movie-data-service tmdb-integration-service movie-ui-service prometheus grafana jaeger postgres-exporter nginx-exporter

echo "Pruning dangling images"
docker image prune -f

echo "Deployment complete!"
