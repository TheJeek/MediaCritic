# Author: Jonas Lanz, Maximilian Stricker
# Dockerfile for movie-ui-service

FROM ubuntu:latest

# Build stage
FROM node:18-alpine AS build

# Set working directory
WORKDIR /app

# Install pnpm
RUN npm install -g pnpm

# Copy package files
COPY package.json pnpm-lock.yaml ./

# Install dependencies using pnpm
RUN pnpm install --frozen-lockfile

# Copy the rest of the app
COPY . .

# Set build-time environment variables
ARG VITE_API_URL=https://jeek.abrdns.com/mediacritic
ARG VITE_TMDB_URL=https://jeek.abrdns.com/mediacritic
ARG VITE_APP_ENV=production

ENV VITE_API_URL=$VITE_API_URL
ENV VITE_TMDB_URL=$VITE_TMDB_URL
ENV VITE_APP_ENV=$VITE_APP_ENV

# Build the app
RUN pnpm run build

# Production stage
FROM nginx:1.23-alpine

# Copy built frontend files to Nginx's default directory
COPY --from=build /app/dist /usr/share/nginx/html/mediacritic

# Copy custom nginx configuration
COPY --from=build /app/nginx.conf /etc/nginx/conf.d/default.conf

# Expose port 80
EXPOSE 80

# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
