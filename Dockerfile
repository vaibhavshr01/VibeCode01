# ================================
# Multi-stage Dockerfile for Spring Boot Inventory Management System
# ================================
# Build command:
#   docker build -t inventory-management:latest .
# Run command:
#   docker run -p 8080:8080 --name inventory-app inventory-management:latest
# Run with custom memory:
#   docker run -p 8080:8080 -e JAVA_OPTS="-Xmx512m -Xms256m" inventory-management:latest
# ================================

# ================================
# Stage 1: Build Stage
# ================================
# Use Maven with OpenJDK 17 to build the application
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

# Set working directory for build
WORKDIR /build

# Copy Maven configuration files first (for better layer caching)
# Docker will cache this layer if pom.xml hasn't changed
COPY pom.xml .

# Download dependencies (cached if pom.xml unchanged)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application (skip tests for faster builds, run tests in CI/CD)
# Creates executable JAR in target/ directory
RUN mvn clean package -DskipTests -B

# Verify JAR was created
RUN ls -lh target/*.jar

# ================================
# Stage 2: Runtime Stage
# ================================
# Use lightweight JRE-only image (no Maven, smaller size)
FROM eclipse-temurin:17-jre-alpine

# Add metadata labels
LABEL maintainer="inventory-team@example.com"
LABEL version="1.0"
LABEL description="Spring Boot Inventory Management System"

# Create non-root user for security
# Running as root is a security risk in production
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR from builder stage
# Use a consistent name for easier updates
COPY --from=builder /build/target/*.jar app.jar

# Change ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose application port
EXPOSE 8080

# Configure JVM memory settings via environment variable
# Default: 256MB min, 512MB max (adjust based on your needs)
# Can be overridden at runtime with -e JAVA_OPTS="..."
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# Additional JVM optimization flags
# -XX:+UseG1GC: Use G1 garbage collector (good for web apps)
# -XX:MaxGCPauseMillis=200: Target max GC pause time
# -XX:+UseContainerSupport: Respect container memory limits
# -Djava.security.egd: Use non-blocking entropy source
ENV JAVA_OPTS="$JAVA_OPTS -XX:+UseContainerSupport -Djava.security.egd=file:/dev/./urandom"

# Health check configuration
# Checks if application is responding on /actuator/health endpoint
# If Spring Boot Actuator is not enabled, checks root endpoint
# interval: Check every 30 seconds
# timeout: Wait 3 seconds for response
# start-period: Wait 40 seconds before first check (app startup time)
# retries: Mark unhealthy after 3 failed checks
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || \
        wget --no-verbose --tries=1 --spider http://localhost:8080/ || exit 1

# Run the application
# Use exec form to ensure signals are properly handled
# $JAVA_OPTS allows runtime JVM tuning
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# ================================
# Build & Run Examples:
# ================================
#
# 1. Build the image:
#    docker build -t inventory-management:latest .
#    docker build -t inventory-management:1.0 .
#
# 2. Run with default settings:
#    docker run -p 8080:8080 --name inventory-app inventory-management:latest
#
# 3. Run with custom memory:
#    docker run -p 8080:8080 -e JAVA_OPTS="-Xmx1g -Xms512m" inventory-management:latest
#
# 4. Run in detached mode:
#    docker run -d -p 8080:8080 --name inventory-app inventory-management:latest
#
# 5. Run with environment variables:
#    docker run -p 8080:8080 \
#      -e SPRING_PROFILES_ACTIVE=prod \
#      -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/inventory \
#      inventory-management:latest
#
# 6. View logs:
#    docker logs -f inventory-app
#
# 7. Check health:
#    docker exec inventory-app wget -qO- http://localhost:8080/actuator/health
#
# 8. Stop and remove:
#    docker stop inventory-app && docker rm inventory-app
#
# ================================
# Image Size Optimization:
# ================================
# Multi-stage build reduces final image size significantly:
# - Builder stage: ~800MB (Maven + JDK + dependencies)
# - Runtime stage: ~200MB (JRE + application JAR only)
#
# The builder stage is discarded after build, only runtime stage
# is included in the final image.
# ================================
