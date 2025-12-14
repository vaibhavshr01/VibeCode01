# Docker Deployment Guide

## Overview

This guide explains how to build and run the Inventory Management System using Docker. The Dockerfile uses a multi-stage build to create an optimized production image.

## Prerequisites

- Docker installed (version 20.10 or higher)
- Docker Desktop running (if on Windows/Mac)
- At least 2GB RAM available for Docker

## Quick Start

```bash
# 1. Build the Docker image
docker build -t inventory-management:latest .

# 2. Run the container
docker run -p 8080:8080 --name inventory-app inventory-management:latest

# 3. Access the application
# Open browser: http://localhost:8080
```

## Docker Image Details

### Multi-Stage Build

The Dockerfile uses two stages to optimize image size:

**Stage 1: Builder**
- Base: `maven:3.9.6-eclipse-temurin-17-alpine`
- Purpose: Compile application with Maven
- Size: ~800MB (discarded after build)

**Stage 2: Runtime**
- Base: `eclipse-temurin:17-jre-alpine`
- Purpose: Run the application
- Size: ~200MB (final image)

### Security Features

✅ **Non-root user**: Application runs as `appuser` (not root)
✅ **Minimal base image**: Alpine Linux (small attack surface)
✅ **No unnecessary tools**: JRE only (no Maven, no JDK)
✅ **Health checks**: Automatic container health monitoring

## Building the Image

### Basic Build

```bash
docker build -t inventory-management:latest .
```

### Build with Tag

```bash
docker build -t inventory-management:1.0.0 .
```

### Build with No Cache (fresh build)

```bash
docker build --no-cache -t inventory-management:latest .
```

### View Build Progress

```bash
docker build -t inventory-management:latest . --progress=plain
```

## Running the Container

### Basic Run (foreground)

```bash
docker run -p 8080:8080 --name inventory-app inventory-management:latest
```

### Run in Detached Mode (background)

```bash
docker run -d -p 8080:8080 --name inventory-app inventory-management:latest
```

### Run with Custom Memory Settings

```bash
# Set max heap to 1GB, min heap to 512MB
docker run -p 8080:8080 \
  -e JAVA_OPTS="-Xmx1g -Xms512m" \
  --name inventory-app \
  inventory-management:latest
```

### Run with Docker Memory Limits

```bash
# Limit container to 1GB RAM total
docker run -p 8080:8080 \
  --memory="1g" \
  --memory-swap="1g" \
  --name inventory-app \
  inventory-management:latest
```

### Run with Production Profile

```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  --name inventory-app \
  inventory-management:latest
```

### Run with External Database

```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/inventory \
  -e SPRING_DATASOURCE_USERNAME=dbuser \
  -e SPRING_DATASOURCE_PASSWORD=dbpass \
  --name inventory-app \
  inventory-management:latest
```

### Run with Volume Mount (for logs)

```bash
docker run -p 8080:8080 \
  -v $(pwd)/logs:/app/logs \
  --name inventory-app \
  inventory-management:latest
```

## Container Management

### View Running Containers

```bash
docker ps
```

### View All Containers (including stopped)

```bash
docker ps -a
```

### View Container Logs

```bash
# Follow logs in real-time
docker logs -f inventory-app

# View last 100 lines
docker logs --tail 100 inventory-app

# View logs with timestamps
docker logs -t inventory-app
```

### Check Container Health

```bash
docker inspect --format='{{.State.Health.Status}}' inventory-app
```

### Execute Commands Inside Container

```bash
# Open shell
docker exec -it inventory-app sh

# Check Java version
docker exec inventory-app java -version

# Check memory usage
docker exec inventory-app ps aux
```

### Stop Container

```bash
docker stop inventory-app
```

### Start Stopped Container

```bash
docker start inventory-app
```

### Restart Container

```bash
docker restart inventory-app
```

### Remove Container

```bash
# Stop and remove
docker stop inventory-app && docker rm inventory-app

# Force remove (even if running)
docker rm -f inventory-app
```

## Image Management

### List Images

```bash
docker images
```

### View Image Details

```bash
docker inspect inventory-management:latest
```

### Remove Image

```bash
docker rmi inventory-management:latest
```

### Tag Image

```bash
docker tag inventory-management:latest inventory-management:1.0.0
```

### Save Image to File

```bash
docker save -o inventory-management.tar inventory-management:latest
```

### Load Image from File

```bash
docker load -i inventory-management.tar
```

## Troubleshooting

### Container Won't Start

```bash
# Check logs for errors
docker logs inventory-app

# Check if port 8080 is already in use
netstat -an | findstr 8080   # Windows
lsof -i :8080                # Linux/Mac
```

### Application Not Accessible

```bash
# Verify container is running
docker ps

# Check health status
docker inspect inventory-app | findstr Health

# Test from inside container
docker exec inventory-app wget -qO- http://localhost:8080/
```

### Out of Memory Errors

```bash
# Increase memory limits
docker run -p 8080:8080 \
  --memory="2g" \
  -e JAVA_OPTS="-Xmx1536m -Xms512m" \
  inventory-management:latest
```

### Build Fails

```bash
# Clear Docker cache
docker builder prune

# Build with no cache
docker build --no-cache -t inventory-management:latest .

# Check Docker disk space
docker system df
```

### Container Crashes Immediately

```bash
# Check exit code
docker ps -a

# View full logs
docker logs inventory-app

# Run with interactive shell for debugging
docker run -it --entrypoint sh inventory-management:latest
```

## Performance Tuning

### Recommended JVM Settings

**Small (512MB RAM):**
```bash
-e JAVA_OPTS="-Xmx384m -Xms128m -XX:+UseG1GC"
```

**Medium (1GB RAM):**
```bash
-e JAVA_OPTS="-Xmx768m -Xms256m -XX:+UseG1GC"
```

**Large (2GB RAM):**
```bash
-e JAVA_OPTS="-Xmx1536m -Xms512m -XX:+UseG1GC"
```

### Monitor Resource Usage

```bash
# Real-time stats
docker stats inventory-app

# Resource limits
docker inspect inventory-app | grep -A 10 HostConfig
```

## Health Checks

The container includes automatic health checks:

- **Interval**: 30 seconds
- **Timeout**: 3 seconds
- **Start Period**: 40 seconds (startup time)
- **Retries**: 3 failures = unhealthy

View health status:
```bash
docker inspect --format='{{json .State.Health}}' inventory-app | jq
```

## Environment Variables

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `JAVA_OPTS` | JVM options | `-Xms256m -Xmx512m` | `-Xmx1g` |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `default` | `prod` |
| `SPRING_DATASOURCE_URL` | Database URL | H2 in-memory | `jdbc:postgresql://db:5432/inventory` |
| `SPRING_DATASOURCE_USERNAME` | DB username | `sa` | `dbuser` |
| `SPRING_DATASOURCE_PASSWORD` | DB password | (empty) | `secret` |
| `SERVER_PORT` | Application port | `8080` | `9090` |

## Best Practices

1. **Always tag your images**: Use semantic versioning (e.g., `1.0.0`)
2. **Use resource limits**: Prevent container from consuming all host resources
3. **Check health status**: Monitor container health regularly
4. **Use external database**: Don't rely on H2 in-memory database for production
5. **Mount volumes for logs**: Persist logs outside container
6. **Use secrets management**: Don't hardcode passwords in run commands
7. **Regular updates**: Rebuild images when base image updates are available

## Next Steps

- **Docker Compose**: See `docker-compose.yml` for multi-container setup
- **Kubernetes**: See `k8s/` directory for Kubernetes deployment files
- **CI/CD**: Integrate Docker build into your CI/CD pipeline
- **Registry**: Push images to Docker Hub or private registry

## Support

For issues or questions:
- Check logs: `docker logs inventory-app`
- View documentation: [README.md](README.md)
- Report issues: GitHub Issues
