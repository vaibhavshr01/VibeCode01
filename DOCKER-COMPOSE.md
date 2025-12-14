# Docker Compose Guide

## Overview

This guide explains how to use Docker Compose to run the Inventory Management System with multiple service configurations.

## Quick Start

### Development Mode (H2 Database)

```bash
# Start services
docker-compose up

# Start in detached mode (background)
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

Access the application at: **http://localhost:8080**

### Production Mode (PostgreSQL)

```bash
# Start with PostgreSQL
docker-compose --profile production up -d

# View logs
docker-compose logs -f app
docker-compose logs -f postgres

# Stop and remove volumes (data will be lost)
docker-compose --profile production down -v
```

Access:
- **Application**: http://localhost:8080
- **PostgreSQL**: localhost:5432

## Service Architecture

### Services Overview

| Service | Description | Profile | Port |
|---------|-------------|---------|------|
| **app** | Spring Boot application | default | 8080 |
| **postgres** | PostgreSQL database | production | 5432 |
| **pgadmin** | Database admin tool | tools | 5050 |

### Service Dependencies

```
app → postgres (in production mode)
pgadmin → postgres
```

## Configuration Modes

### 1. Development Mode (Default)

**Features:**
- ✅ H2 in-memory database
- ✅ Fast startup
- ✅ No data persistence
- ✅ Ideal for testing

**Start:**
```bash
docker-compose up
```

**Use Case:** Local development, testing, demos

### 2. Production Mode

**Features:**
- ✅ PostgreSQL database
- ✅ Data persistence
- ✅ Production-ready
- ✅ Volume backups

**Start:**
```bash
docker-compose --profile production up -d
```

**Use Case:** Production deployment, staging environment

### 3. Development with Tools

**Features:**
- ✅ PostgreSQL database
- ✅ PgAdmin for database management
- ✅ Visual query tools

**Start:**
```bash
docker-compose --profile production --profile tools up -d
```

**Access PgAdmin:**
- URL: http://localhost:5050
- Email: admin@example.com
- Password: admin

**Connect to Database in PgAdmin:**
1. Click "Add New Server"
2. General tab:
   - Name: Inventory DB
3. Connection tab:
   - Host: postgres
   - Port: 5432
   - Database: inventorydb
   - Username: inventory
   - Password: inventory_pass_change_me

## Environment Configuration

### Using .env File

Create a `.env` file in the project root:

```bash
# Copy template
cp .env.example .env

# Edit values
notepad .env  # Windows
nano .env     # Linux/Mac
```

**Example .env:**
```env
# Spring Profile
SPRING_PROFILE=prod

# Database
DATABASE_URL=jdbc:postgresql://postgres:5432/inventorydb
DATABASE_USER=inventory
DATABASE_PASSWORD=secure_password_here

# PostgreSQL
POSTGRES_DB=inventorydb
POSTGRES_USER=inventory
POSTGRES_PASSWORD=secure_password_here

# JVM
JAVA_OPTS=-Xms512m -Xmx1g -XX:+UseG1GC

# Logging
LOG_LEVEL=INFO
APP_LOG_LEVEL=DEBUG
```

### Environment Variables Reference

| Variable | Description | Default | Production |
|----------|-------------|---------|------------|
| `SPRING_PROFILE` | Active Spring profile | `default` | `prod` |
| `DATABASE_URL` | JDBC connection URL | H2 in-memory | `jdbc:postgresql://postgres:5432/inventorydb` |
| `DATABASE_USER` | Database username | `sa` | `inventory` |
| `DATABASE_PASSWORD` | Database password | (empty) | (set securely) |
| `POSTGRES_DB` | PostgreSQL database name | - | `inventorydb` |
| `POSTGRES_USER` | PostgreSQL username | - | `inventory` |
| `POSTGRES_PASSWORD` | PostgreSQL password | - | (set securely) |
| `JAVA_OPTS` | JVM options | `-Xms256m -Xmx512m` | `-Xms512m -Xmx1g` |
| `DDL_AUTO` | Hibernate DDL mode | `update` | `validate` |
| `SHOW_SQL` | Show SQL queries | `false` | `false` |
| `LOG_LEVEL` | Root log level | `INFO` | `WARN` |
| `APP_LOG_LEVEL` | Application log level | `DEBUG` | `INFO` |

## Common Operations

### Build and Start

```bash
# Build images and start services
docker-compose up --build

# Force rebuild (no cache)
docker-compose build --no-cache
docker-compose up
```

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f app
docker-compose logs -f postgres

# Last 100 lines
docker-compose logs --tail=100 app

# With timestamps
docker-compose logs -f -t app
```

### Service Management

```bash
# Start services
docker-compose start

# Stop services (keep containers)
docker-compose stop

# Restart services
docker-compose restart

# Restart specific service
docker-compose restart app

# Stop and remove containers
docker-compose down

# Stop, remove containers, and delete volumes
docker-compose down -v
```

### Execute Commands in Containers

```bash
# Open shell in app container
docker-compose exec app sh

# Check Java version
docker-compose exec app java -version

# View files
docker-compose exec app ls -la /app

# Connect to PostgreSQL
docker-compose exec postgres psql -U inventory -d inventorydb
```

### Health Checks

```bash
# Check service status
docker-compose ps

# Check app health
docker-compose exec app wget -qO- http://localhost:8080/actuator/health

# Check database connection
docker-compose exec postgres pg_isready -U inventory
```

### Data Management

```bash
# List volumes
docker volume ls | grep inventory

# Backup PostgreSQL data
docker-compose exec postgres pg_dump -U inventory inventorydb > backup.sql

# Restore PostgreSQL data
cat backup.sql | docker-compose exec -T postgres psql -U inventory inventorydb

# Remove all data (careful!)
docker-compose down -v
```

## Volume Persistence

### Application Logs

**Location:** `./logs/`

```bash
# View logs on host
ls -la ./logs/
tail -f ./logs/spring.log
```

### PostgreSQL Data

**Volume:** `inventory-postgres-data`

```bash
# Inspect volume
docker volume inspect inventory-postgres-data

# Backup volume
docker run --rm \
  -v inventory-postgres-data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/postgres-backup.tar.gz /data

# Restore volume
docker run --rm \
  -v inventory-postgres-data:/data \
  -v $(pwd):/backup \
  alpine tar xzf /backup/postgres-backup.tar.gz -C /
```

## Resource Limits

Uncomment in `docker-compose.yml`:

```yaml
deploy:
  resources:
    limits:
      cpus: '1.0'
      memory: 1G
    reservations:
      cpus: '0.5'
      memory: 512M
```

Apply limits:
```bash
docker-compose up -d
```

Monitor resource usage:
```bash
docker stats
```

## Networking

### Service Communication

Services communicate via service names:
- `app` can reach `postgres` at `postgres:5432`
- Internal DNS resolution provided by Docker

### External Access

| Service | Internal | External |
|---------|----------|----------|
| app | 8080 | localhost:8080 |
| postgres | 5432 | localhost:5432 |
| pgadmin | 80 | localhost:5050 |

## Troubleshooting

### Services Won't Start

```bash
# Check logs
docker-compose logs

# Check specific service
docker-compose logs postgres

# Verify docker-compose.yml syntax
docker-compose config

# Rebuild images
docker-compose up --build --force-recreate
```

### Database Connection Issues

```bash
# Check if PostgreSQL is ready
docker-compose exec postgres pg_isready

# View PostgreSQL logs
docker-compose logs postgres

# Test connection from app
docker-compose exec app wget -qO- http://localhost:8080/actuator/health
```

### Port Already in Use

```bash
# Check what's using port 8080
netstat -ano | findstr :8080  # Windows
lsof -i :8080                 # Linux/Mac

# Change port in docker-compose.yml
ports:
  - "8081:8080"  # Use 8081 on host
```

### Out of Memory

```bash
# Increase memory limits in docker-compose.yml
environment:
  JAVA_OPTS: "-Xmx1g -Xms512m"

# Or increase Docker Desktop memory
# Settings → Resources → Memory → Increase
```

### Volume Permission Issues

```bash
# Fix log directory permissions
mkdir -p logs
chmod 777 logs  # Development only!

# Or run as root (not recommended)
user: root
```

## Production Deployment

### Security Checklist

- [ ] Change default passwords in `.env`
- [ ] Use secrets management (Docker Secrets, Vault)
- [ ] Set `DDL_AUTO=validate` (not `update`)
- [ ] Enable HTTPS/TLS
- [ ] Restrict PostgreSQL port (remove external mapping)
- [ ] Use non-root user in containers
- [ ] Enable firewall rules
- [ ] Regular backup strategy
- [ ] Monitor resource usage
- [ ] Set up log rotation

### Production .env Example

```env
SPRING_PROFILE=prod
DATABASE_URL=jdbc:postgresql://postgres:5432/inventorydb
DATABASE_USER=inventory
DATABASE_PASSWORD=<use-secrets-management>
POSTGRES_DB=inventorydb
POSTGRES_USER=inventory
POSTGRES_PASSWORD=<use-secrets-management>
JAVA_OPTS=-Xms512m -Xmx1g -XX:+UseG1GC
DDL_AUTO=validate
SHOW_SQL=false
LOG_LEVEL=WARN
APP_LOG_LEVEL=INFO
```

### Start in Production Mode

```bash
# Load environment variables
source .env

# Start with production profile
docker-compose --profile production up -d

# Verify services are running
docker-compose ps

# Check health
curl http://localhost:8080/actuator/health

# Monitor logs
docker-compose logs -f --tail=100
```

## Best Practices

1. **Always use .env file** - Never hardcode secrets in docker-compose.yml
2. **Use profiles** - Separate dev and prod configurations
3. **Set resource limits** - Prevent resource exhaustion
4. **Enable health checks** - Auto-restart unhealthy containers
5. **Persist volumes** - Don't lose data on restart
6. **Monitor logs** - Use log aggregation in production
7. **Regular backups** - Automate database backups
8. **Use restart policies** - `unless-stopped` for production
9. **Network isolation** - Use internal networks where possible
10. **Keep images updated** - Regular security updates

## Next Steps

- **Kubernetes**: Migrate to k8s for orchestration
- **CI/CD**: Integrate with Jenkins/GitHub Actions
- **Monitoring**: Add Prometheus/Grafana
- **Load Balancer**: Add Nginx/Traefik
- **SSL/TLS**: Configure HTTPS
- **Backup Automation**: Scheduled PostgreSQL backups

## Support

For issues or questions:
- Check logs: `docker-compose logs -f`
- View documentation: [DOCKER.md](DOCKER.md)
- Docker Compose docs: https://docs.docker.com/compose/
