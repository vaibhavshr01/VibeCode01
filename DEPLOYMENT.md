# Deployment Guide

## Table of Contents

- [Prerequisites](#prerequisites)
- [Environment Configuration](#environment-configuration)
- [Docker Deployment](#docker-deployment)
- [Kubernetes Deployment](#kubernetes-deployment)
- [Cloud Deployments](#cloud-deployments)
- [Health Checks](#health-checks)
- [Monitoring & Logging](#monitoring--logging)
- [Database Management](#database-management)
- [Security Considerations](#security-considerations)
- [Troubleshooting](#troubleshooting)
- [Rollback Procedures](#rollback-procedures)

---

## Prerequisites

### System Requirements

**Minimum:**
- CPU: 2 cores
- RAM: 2GB
- Disk: 10GB
- OS: Linux (Ubuntu 20.04+), Windows Server, macOS

**Recommended (Production):**
- CPU: 4+ cores
- RAM: 4-8GB
- Disk: 50GB SSD
- OS: Linux (Ubuntu 22.04 LTS)

### Software Dependencies

| Software | Version | Required | Purpose |
|----------|---------|----------|---------|
| Docker | 20.10+ | Yes | Container runtime |
| Docker Compose | 2.0+ | Optional | Multi-container orchestration |
| Java | 17+ | No (if using Docker) | Run without container |
| Maven | 3.8+ | No (if using Docker) | Build from source |
| PostgreSQL | 15+ | No (included in compose) | Production database |
| Kubernetes | 1.24+ | Optional | Container orchestration |

### Network Requirements

**Inbound Ports:**
- `8080` - Application HTTP
- `8443` - Application HTTPS (if configured)
- `5432` - PostgreSQL (if external access needed)

**Outbound:**
- Internet access (for dependency downloads)
- Database connections (if external DB)

### Pre-Deployment Checklist

- [ ] Docker installed and running
- [ ] Sufficient disk space (10GB+)
- [ ] Ports 8080, 5432 available
- [ ] Environment variables configured
- [ ] Database credentials ready
- [ ] SSL certificates (for production)
- [ ] Backup storage configured
- [ ] Monitoring tools ready

---

## Environment Configuration

### Environment Variables

Create `.env` file in project root:

```bash
# Copy template
cp .env.example .env

# Edit configuration
nano .env  # Linux/Mac
notepad .env  # Windows
```

#### Development Environment

```env
# Application
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080

# Database (H2 in-memory)
SPRING_DATASOURCE_URL=jdbc:h2:mem:inventorydb
SPRING_DATASOURCE_USERNAME=sa
SPRING_DATASOURCE_PASSWORD=

# JVM Settings
JAVA_OPTS=-Xms256m -Xmx512m -XX:+UseG1GC

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_WORKSHOP_INVENTORY=DEBUG

# Hibernate
SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop
SPRING_JPA_SHOW_SQL=true
```

#### Staging Environment

```env
# Application
SPRING_PROFILES_ACTIVE=staging
SERVER_PORT=8080

# Database (PostgreSQL)
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/inventory_staging
SPRING_DATASOURCE_USERNAME=inventory_staging
SPRING_DATASOURCE_PASSWORD=<SECURE_PASSWORD>
POSTGRES_DB=inventory_staging
POSTGRES_USER=inventory_staging
POSTGRES_PASSWORD=<SECURE_PASSWORD>

# JVM Settings
JAVA_OPTS=-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_WORKSHOP_INVENTORY=DEBUG

# Hibernate
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=false

# Connection Pool
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=20
SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=5
```

#### Production Environment

```env
# Application
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080

# Database (PostgreSQL)
SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db-host:5432/inventory_prod
SPRING_DATASOURCE_USERNAME=inventory_prod
SPRING_DATASOURCE_PASSWORD=<USE_SECRETS_MANAGER>
POSTGRES_DB=inventory_prod
POSTGRES_USER=inventory_prod
POSTGRES_PASSWORD=<USE_SECRETS_MANAGER>

# JVM Settings (optimized for production)
JAVA_OPTS=-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs

# Logging (reduced verbosity)
LOGGING_LEVEL_ROOT=WARN
LOGGING_LEVEL_COM_WORKSHOP_INVENTORY=INFO

# Hibernate (no schema modifications)
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_JPA_SHOW_SQL=false

# Connection Pool (production sizing)
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=50
SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=10
SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT=30000
SPRING_DATASOURCE_HIKARI_IDLE_TIMEOUT=600000
SPRING_DATASOURCE_HIKARI_MAX_LIFETIME=1800000

# Security
SERVER_SSL_ENABLED=true
SERVER_SSL_KEY_STORE=/app/config/keystore.p12
SERVER_SSL_KEY_STORE_PASSWORD=<SECURE_PASSWORD>
SERVER_SSL_KEY_STORE_TYPE=PKCS12

# CORS (restrict origins)
ALLOWED_ORIGINS=https://inventory.example.com

# Actuator (restrict endpoints)
MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE=health,info,metrics
MANAGEMENT_ENDPOINT_HEALTH_SHOW_DETAILS=when-authorized
```

### Secrets Management

**Do NOT store secrets in .env files in production!**

#### Using Docker Secrets

```bash
# Create secrets
echo "db_password" | docker secret create db_password -
echo "db_username" | docker secret create db_username -

# Use in docker-compose.yml
services:
  app:
    secrets:
      - db_username
      - db_password
    environment:
      SPRING_DATASOURCE_USERNAME_FILE: /run/secrets/db_username
      SPRING_DATASOURCE_PASSWORD_FILE: /run/secrets/db_password
```

#### Using Environment-Specific Secrets

**AWS Secrets Manager:**
```bash
aws secretsmanager get-secret-value --secret-id prod/inventory/db-password
```

**HashiCorp Vault:**
```bash
vault kv get secret/inventory/prod/database
```

**Azure Key Vault:**
```bash
az keyvault secret show --vault-name inventory-vault --name db-password
```

---

## Docker Deployment

### Quick Deployment (Development)

```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/aditi-vibe-code-demo.git
cd aditi-vibe-code-demo

# Start with H2 in-memory database
docker-compose up -d

# View logs
docker-compose logs -f app

# Access application
curl http://localhost:8080/actuator/health
```

### Production Deployment (PostgreSQL)

#### Step 1: Prepare Environment

```bash
# Create production .env file
cp .env.example .env

# Edit with production values
nano .env

# Set secure permissions
chmod 600 .env
```

#### Step 2: Build Docker Image

```bash
# Option A: Build from source
docker build -t inventory-management:1.0.0 .

# Option B: Use build script
.\docker-build.ps1 -Tag "1.0.0"  # Windows
./docker-build.sh 1.0.0          # Linux/Mac

# Verify image
docker images inventory-management
```

#### Step 3: Start Services

```bash
# Start with PostgreSQL
docker-compose --profile production up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f app
docker-compose logs -f postgres
```

#### Step 4: Verify Deployment

```bash
# Wait for application to start (30-40 seconds)
sleep 40

# Check health
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}

# Test API endpoint
curl http://localhost:8080/api/reports/inventory-value-by-category

# Check database connection
docker-compose exec postgres psql -U inventory -d inventorydb -c "SELECT version();"
```

#### Step 5: Configure Firewall

```bash
# Allow application port
sudo ufw allow 8080/tcp

# Restrict PostgreSQL (internal only)
sudo ufw deny 5432/tcp

# Reload firewall
sudo ufw reload
```

### Single Container Deployment

```bash
# Run without docker-compose
docker run -d \
  --name inventory-app \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/inventorydb \
  -e SPRING_DATASOURCE_USERNAME=inventory \
  -e SPRING_DATASOURCE_PASSWORD=<password> \
  -e JAVA_OPTS="-Xms512m -Xmx1g" \
  -v $(pwd)/logs:/app/logs \
  --restart unless-stopped \
  inventory-management:1.0.0

# View logs
docker logs -f inventory-app

# Check health
docker exec inventory-app wget -qO- http://localhost:8080/actuator/health
```

### Multi-Host Deployment (Docker Swarm)

#### Step 1: Initialize Swarm

```bash
# On manager node
docker swarm init --advertise-addr <MANAGER-IP>

# On worker nodes (use token from init command)
docker swarm join --token <TOKEN> <MANAGER-IP>:2377
```

#### Step 2: Create Overlay Network

```bash
docker network create --driver overlay inventory-network
```

#### Step 3: Deploy Stack

```bash
# Deploy from docker-compose.yml
docker stack deploy -c docker-compose.yml inventory

# Check services
docker stack services inventory

# View logs
docker service logs -f inventory_app
```

---

## Kubernetes Deployment

### Prerequisites

- Kubernetes cluster (v1.24+)
- kubectl configured
- Container registry access

### Create Kubernetes Manifests

#### 1. Namespace

```yaml
# k8s/namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: inventory
```

#### 2. ConfigMap

```yaml
# k8s/configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: inventory-config
  namespace: inventory
data:
  SPRING_PROFILES_ACTIVE: "prod"
  LOGGING_LEVEL_ROOT: "INFO"
  SPRING_JPA_HIBERNATE_DDL_AUTO: "validate"
```

#### 3. Secret

```yaml
# k8s/secret.yaml
apiVersion: v1
kind: Secret
metadata:
  name: inventory-secret
  namespace: inventory
type: Opaque
stringData:
  DB_USERNAME: "inventory"
  DB_PASSWORD: "<base64-encoded-password>"
```

#### 4. Deployment

```yaml
# k8s/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: inventory-app
  namespace: inventory
spec:
  replicas: 3
  selector:
    matchLabels:
      app: inventory
  template:
    metadata:
      labels:
        app: inventory
    spec:
      containers:
      - name: inventory
        image: ghcr.io/YOUR_USERNAME/inventory-management:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: inventory-secret
              key: DB_USERNAME
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: inventory-secret
              key: DB_PASSWORD
        envFrom:
        - configMapRef:
            name: inventory-config
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 5
```

#### 5. Service

```yaml
# k8s/service.yaml
apiVersion: v1
kind: Service
metadata:
  name: inventory-service
  namespace: inventory
spec:
  selector:
    app: inventory
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

### Deploy to Kubernetes

```bash
# Create namespace
kubectl apply -f k8s/namespace.yaml

# Apply configurations
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml

# Deploy application
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml

# Check status
kubectl get pods -n inventory
kubectl get svc -n inventory

# View logs
kubectl logs -f -n inventory -l app=inventory

# Scale deployment
kubectl scale deployment inventory-app --replicas=5 -n inventory
```

---

## Cloud Deployments

### AWS ECS (Elastic Container Service)

#### Prerequisites
- AWS CLI configured
- ECR repository created

#### Deploy Steps

```bash
# 1. Build and push image
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com
docker tag inventory-management:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/inventory:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/inventory:latest

# 2. Create task definition (JSON file)
# 3. Create ECS cluster
aws ecs create-cluster --cluster-name inventory-cluster

# 4. Create service
aws ecs create-service \
  --cluster inventory-cluster \
  --service-name inventory-service \
  --task-definition inventory-task \
  --desired-count 2 \
  --launch-type FARGATE
```

### Azure Container Instances

```bash
# Login to Azure
az login

# Create resource group
az group create --name inventory-rg --location eastus

# Deploy container
az container create \
  --resource-group inventory-rg \
  --name inventory-app \
  --image ghcr.io/YOUR_USERNAME/inventory-management:latest \
  --dns-name-label inventory-app \
  --ports 8080 \
  --environment-variables \
    SPRING_PROFILES_ACTIVE=prod \
    SPRING_DATASOURCE_URL=<connection-string>
```

### Google Cloud Run

```bash
# Build and deploy in one command
gcloud run deploy inventory-app \
  --source . \
  --region us-central1 \
  --platform managed \
  --allow-unauthenticated \
  --set-env-vars SPRING_PROFILES_ACTIVE=prod
```

---

## Health Checks

### Endpoints

| Endpoint | Purpose | Response |
|----------|---------|----------|
| `/actuator/health` | Overall health | `{"status":"UP"}` |
| `/actuator/health/liveness` | Liveness probe | `{"status":"UP"}` |
| `/actuator/health/readiness` | Readiness probe | `{"status":"UP"}` |
| `/actuator/info` | Application info | Version, build details |
| `/actuator/metrics` | Metrics | Performance metrics |

### Health Check Scripts

#### Bash Script

```bash
#!/bin/bash
# health-check.sh

HOST="${1:-localhost}"
PORT="${2:-8080}"
MAX_RETRIES=30
RETRY_INTERVAL=2

echo "Checking health of $HOST:$PORT..."

for i in $(seq 1 $MAX_RETRIES); do
  if curl -f -s "http://$HOST:$PORT/actuator/health" > /dev/null 2>&1; then
    echo "✓ Application is healthy!"
    exit 0
  fi
  echo "Attempt $i/$MAX_RETRIES: Not ready yet, waiting..."
  sleep $RETRY_INTERVAL
done

echo "✗ Application failed to become healthy after $MAX_RETRIES attempts"
exit 1
```

#### PowerShell Script

```powershell
# health-check.ps1
param(
    [string]$Host = "localhost",
    [int]$Port = 8080,
    [int]$MaxRetries = 30,
    [int]$RetryInterval = 2
)

$url = "http://${Host}:${Port}/actuator/health"
Write-Host "Checking health of $url..."

for ($i = 1; $i -le $MaxRetries; $i++) {
    try {
        $response = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        if ($response.StatusCode -eq 200) {
            Write-Host "✓ Application is healthy!" -ForegroundColor Green
            exit 0
        }
    } catch {
        Write-Host "Attempt $i/$MaxRetries: Not ready yet, waiting..." -ForegroundColor Yellow
        Start-Sleep -Seconds $RetryInterval
    }
}

Write-Host "✗ Application failed to become healthy" -ForegroundColor Red
exit 1
```

### Configure Load Balancer Health Checks

**Nginx:**
```nginx
upstream inventory_backend {
    server localhost:8080 max_fails=3 fail_timeout=30s;

    # Health check
    check interval=3000 rise=2 fall=3 timeout=1000;
    check_http_send "GET /actuator/health HTTP/1.0\r\n\r\n";
    check_http_expect_alive http_2xx http_3xx;
}
```

**HAProxy:**
```
backend inventory_servers
    option httpchk GET /actuator/health
    http-check expect status 200
    server app1 localhost:8080 check inter 5s
```

---

## Monitoring & Logging

### Application Logs

#### Docker Logs

```bash
# View real-time logs
docker-compose logs -f app

# Last 100 lines
docker-compose logs --tail=100 app

# Save logs to file
docker-compose logs app > app-logs.txt

# Filter by time
docker-compose logs --since="2024-01-01T00:00:00" app
```

#### Log Files (Volume Mount)

```bash
# Application logs mounted to ./logs
tail -f logs/spring.log

# Rotate logs (prevent disk full)
logrotate /etc/logrotate.d/inventory
```

### Log Configuration

Add to `application-prod.properties`:

```properties
# Logging
logging.file.name=/app/logs/application.log
logging.file.max-size=10MB
logging.file.max-history=30
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# Log levels
logging.level.root=WARN
logging.level.com.workshop.inventory=INFO
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=WARN
```

### Centralized Logging

#### ELK Stack (Elasticsearch, Logstash, Kibana)

Add to `docker-compose.yml`:

```yaml
services:
  elasticsearch:
    image: elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
    ports:
      - "9200:9200"

  logstash:
    image: logstash:8.11.0
    volumes:
      - ./logstash.conf:/usr/share/logstash/pipeline/logstash.conf

  kibana:
    image: kibana:8.11.0
    ports:
      - "5601:5601"
```

#### Promtail + Loki + Grafana

```yaml
services:
  loki:
    image: grafana/loki:latest
    ports:
      - "3100:3100"

  promtail:
    image: grafana/promtail:latest
    volumes:
      - ./logs:/var/log
      - ./promtail-config.yml:/etc/promtail/config.yml

  grafana:
    image: grafana/grafana:latest
    ports:
      - "3000:3000"
```

### Metrics & Monitoring

#### Prometheus Metrics

Add dependency to `pom.xml`:

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Enable in `application.properties`:

```properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.metrics.export.prometheus.enabled=true
```

Access metrics:
```bash
curl http://localhost:8080/actuator/prometheus
```

#### Prometheus Configuration

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'inventory-app'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['inventory-app:8080']
```

#### Grafana Dashboards

Import Spring Boot dashboard (ID: 4701):
- JVM memory usage
- HTTP request rates
- Database connection pool
- GC statistics

### Alerting

#### Prometheus Alerts

```yaml
# alerts.yml
groups:
  - name: inventory_alerts
    rules:
      - alert: HighMemoryUsage
        expr: jvm_memory_used_bytes / jvm_memory_max_bytes > 0.9
        for: 5m
        annotations:
          summary: "High memory usage detected"

      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status="500"}[5m]) > 0.1
        annotations:
          summary: "High error rate detected"
```

---

## Database Management

### Initial Setup

#### Create Production Database

```sql
-- Connect to PostgreSQL as admin
psql -U postgres

-- Create database and user
CREATE DATABASE inventory_prod;
CREATE USER inventory_prod WITH ENCRYPTED PASSWORD '<secure_password>';
GRANT ALL PRIVILEGES ON DATABASE inventory_prod TO inventory_prod;

-- Connect to new database
\c inventory_prod

-- Grant schema permissions
GRANT ALL ON SCHEMA public TO inventory_prod;
```

### Database Migrations

#### Using Flyway

Add to `pom.xml`:

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

Create migration files in `src/main/resources/db/migration/`:

```sql
-- V1__Initial_schema.sql
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- V2__Add_indexes.sql
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_stock_warehouse ON stock(warehouse_id);
```

### Backup Strategies

#### Automated Backup Script

```bash
#!/bin/bash
# backup-database.sh

BACKUP_DIR="/backup/postgres"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/inventory_backup_$TIMESTAMP.sql"

# Create backup directory
mkdir -p $BACKUP_DIR

# Perform backup
docker-compose exec -T postgres pg_dump -U inventory inventorydb > $BACKUP_FILE

# Compress backup
gzip $BACKUP_FILE

# Delete backups older than 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

echo "Backup completed: $BACKUP_FILE.gz"
```

#### Schedule with Cron

```bash
# Edit crontab
crontab -e

# Add daily backup at 2 AM
0 2 * * * /path/to/backup-database.sh
```

### Restore Database

```bash
# From backup file
gunzip -c inventory_backup_20240101_020000.sql.gz | \
  docker-compose exec -T postgres psql -U inventory inventorydb

# Or use pg_restore
docker-compose exec -T postgres pg_restore -U inventory -d inventorydb < backup.dump
```

---

## Security Considerations

### SSL/TLS Configuration

#### Generate Self-Signed Certificate (Development)

```bash
keytool -genkeypair \
  -alias inventory \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore keystore.p12 \
  -validity 365
```

#### Configure Spring Boot

```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=inventory
```

### Network Security

#### Docker Network Isolation

```yaml
# docker-compose.yml
networks:
  frontend:
    driver: bridge
  backend:
    driver: bridge
    internal: true  # No external access

services:
  app:
    networks:
      - frontend
      - backend

  postgres:
    networks:
      - backend  # Only accessible from app
```

#### Firewall Rules

```bash
# Allow only application port
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 8080/tcp
sudo ufw allow 22/tcp  # SSH
sudo ufw enable
```

### Application Security

#### Enable Spring Security

Add to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

#### Rate Limiting

Use Bucket4j or nginx rate limiting:

```nginx
limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;

location /api/ {
    limit_req zone=api_limit burst=20 nodelay;
    proxy_pass http://inventory_backend;
}
```

### Regular Security Updates

```bash
# Update base images
docker pull eclipse-temurin:17-jre-alpine

# Rebuild application
docker build -t inventory-management:latest .

# Scan for vulnerabilities
docker scan inventory-management:latest

# Update dependencies
mvn versions:use-latest-releases
mvn clean install
```

---

## Troubleshooting

### Application Won't Start

**Symptom:** Container starts but exits immediately

**Diagnosis:**
```bash
# Check logs
docker-compose logs app

# Check exit code
docker-compose ps

# Inspect container
docker inspect inventory-app
```

**Common Causes:**

1. **Port already in use**
   ```bash
   # Find process using port 8080
   netstat -ano | findstr :8080  # Windows
   lsof -i :8080                 # Linux/Mac

   # Kill process or change port
   docker-compose down
   # Edit docker-compose.yml: "8081:8080"
   docker-compose up -d
   ```

2. **Database connection failed**
   ```bash
   # Check database is running
   docker-compose ps postgres

   # Test connection
   docker-compose exec postgres pg_isready

   # Verify credentials in .env
   ```

3. **Out of memory**
   ```bash
   # Increase memory in docker-compose.yml
   environment:
     JAVA_OPTS: "-Xmx1g -Xms512m"
   ```

### High Memory Usage

**Symptom:** Application using excessive memory

**Diagnosis:**
```bash
# Check memory usage
docker stats inventory-app

# Get heap dump
docker exec inventory-app jmap -dump:live,format=b,file=/tmp/heap.bin 1

# Analyze with VisualVM or Eclipse MAT
```

**Solutions:**

1. **Tune JVM settings**
   ```bash
   JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
   ```

2. **Enable GC logging**
   ```bash
   JAVA_OPTS="$JAVA_OPTS -Xlog:gc*:file=/app/logs/gc.log"
   ```

3. **Review connection pool settings**
   ```properties
   spring.datasource.hikari.maximum-pool-size=20
   spring.datasource.hikari.minimum-idle=5
   ```

### Slow Performance

**Symptom:** API responses are slow

**Diagnosis:**
```bash
# Check response times
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/api/reports/inventory-value-by-category

# curl-format.txt:
time_namelookup:  %{time_namelookup}\n
time_connect:  %{time_connect}\n
time_starttransfer:  %{time_starttransfer}\n
time_total:  %{time_total}\n

# Check database queries
docker-compose logs app | grep "Hibernate:"

# Monitor with actuator
curl http://localhost:8080/actuator/metrics/http.server.requests
```

**Solutions:**

1. **Enable database query logging temporarily**
   ```properties
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
   ```

2. **Add database indexes**
   ```sql
   CREATE INDEX idx_stock_product_warehouse ON stock(product_id, warehouse_id);
   CREATE INDEX idx_product_category ON products(category_id);
   ```

3. **Increase connection pool**
   ```properties
   spring.datasource.hikari.maximum-pool-size=50
   ```

### Database Connection Pool Exhausted

**Symptom:** `HikariPool - Connection is not available`

**Solutions:**

1. **Increase pool size**
   ```properties
   spring.datasource.hikari.maximum-pool-size=30
   spring.datasource.hikari.connection-timeout=60000
   ```

2. **Fix connection leaks**
   ```properties
   spring.datasource.hikari.leak-detection-threshold=60000
   ```

3. **Review transaction management**
   - Ensure `@Transactional` is used correctly
   - Close resources properly in finally blocks

### Data Not Persisting

**Symptom:** Data disappears after restart

**Diagnosis:**
```bash
# Check if using H2 in-memory
docker-compose exec app env | grep DATASOURCE

# Check volume mounts
docker volume ls
docker volume inspect inventory-postgres-data
```

**Solutions:**

1. **Verify PostgreSQL profile active**
   ```bash
   docker-compose --profile production up -d
   ```

2. **Check volume is mounted**
   ```yaml
   services:
     postgres:
       volumes:
         - postgres-data:/var/lib/postgresql/data
   ```

3. **Verify DDL auto setting**
   ```properties
   spring.jpa.hibernate.ddl-auto=update  # Not create-drop!
   ```

---

## Rollback Procedures

### Docker Rollback

#### Quick Rollback (Same Host)

```bash
# Stop current version
docker-compose down

# Revert to previous image
docker tag inventory-management:1.0.0 inventory-management:latest

# Or pull previous version
docker pull ghcr.io/YOUR_USERNAME/inventory-management:1.0.0
docker tag ghcr.io/YOUR_USERNAME/inventory-management:1.0.0 inventory-management:latest

# Restart services
docker-compose --profile production up -d

# Verify health
./health-check.sh
```

#### Automated Rollback Script

```bash
#!/bin/bash
# rollback.sh

PREVIOUS_VERSION=$1

if [ -z "$PREVIOUS_VERSION" ]; then
    echo "Usage: ./rollback.sh <version>"
    echo "Example: ./rollback.sh 1.0.0"
    exit 1
fi

echo "Rolling back to version $PREVIOUS_VERSION..."

# Stop current deployment
docker-compose down

# Backup current database
./backup-database.sh

# Pull previous version
docker pull inventory-management:$PREVIOUS_VERSION
docker tag inventory-management:$PREVIOUS_VERSION inventory-management:latest

# Start services
docker-compose --profile production up -d

# Wait for health check
sleep 30

# Verify deployment
if ./health-check.sh; then
    echo "✓ Rollback successful!"
else
    echo "✗ Rollback failed! Check logs."
    docker-compose logs app
    exit 1
fi
```

### Kubernetes Rollback

```bash
# View rollout history
kubectl rollout history deployment/inventory-app -n inventory

# Rollback to previous version
kubectl rollout undo deployment/inventory-app -n inventory

# Rollback to specific revision
kubectl rollout undo deployment/inventory-app --to-revision=2 -n inventory

# Check rollout status
kubectl rollout status deployment/inventory-app -n inventory
```

### Database Rollback

#### Before Schema Changes

```bash
# 1. Create backup before deployment
./backup-database.sh

# 2. Note current migration version
docker-compose exec postgres psql -U inventory -d inventorydb -c \
  "SELECT version FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1;"

# 3. If rollback needed, restore backup
gunzip -c backup.sql.gz | docker-compose exec -T postgres psql -U inventory -d inventorydb
```

#### Flyway Rollback

```bash
# Undo last migration (if undo script exists)
mvn flyway:undo

# Or restore from backup
./restore-database.sh backup_20240101_020000.sql.gz
```

### Blue-Green Deployment (Zero Downtime)

#### Setup

```yaml
# docker-compose.blue-green.yml
services:
  app-blue:
    image: inventory-management:1.0.0
    container_name: inventory-blue
    ports:
      - "8080:8080"

  app-green:
    image: inventory-management:1.1.0
    container_name: inventory-green
    ports:
      - "8081:8080"

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
```

#### Switch Traffic

```bash
# Deploy green (new version)
docker-compose -f docker-compose.blue-green.yml up -d app-green

# Verify green is healthy
curl http://localhost:8081/actuator/health

# Switch nginx to green
# Edit nginx.conf: proxy_pass http://app-green:8080;
nginx -s reload

# Monitor for issues

# If OK, stop blue
docker-compose -f docker-compose.blue-green.yml stop app-blue

# If issues, switch back to blue
# Edit nginx.conf: proxy_pass http://app-blue:8080;
nginx -s reload
```

### Rollback Checklist

- [ ] Stop current deployment
- [ ] Backup database (if not already done)
- [ ] Pull/tag previous container image
- [ ] Restore previous configuration files
- [ ] Start services with previous version
- [ ] Run health checks
- [ ] Verify critical functionality
- [ ] Monitor logs for errors
- [ ] Restore database if schema changed
- [ ] Notify team of rollback
- [ ] Document rollback reason
- [ ] Plan fix for next deployment

---

## Post-Deployment

### Smoke Tests

```bash
# Run after deployment
./smoke-tests.sh

# Contents of smoke-tests.sh:
#!/bin/bash
set -e

echo "Running smoke tests..."

# Test health endpoint
curl -f http://localhost:8080/actuator/health

# Test API endpoints
curl -f http://localhost:8080/api/reports/inventory-value-by-category
curl -f http://localhost:8080/api/reports/warehouse-utilization

# Test dashboard
curl -f http://localhost:8080/ | grep "Inventory Management"

echo "✓ All smoke tests passed!"
```

### Monitoring Setup

1. **Set up dashboards**: Grafana/Kibana
2. **Configure alerts**: High error rates, memory issues
3. **Enable log aggregation**: ELK/Loki
4. **Schedule backups**: Daily database backups
5. **Document procedures**: Update runbooks

### Performance Baseline

```bash
# Run load test with Apache Bench
ab -n 1000 -c 10 http://localhost:8080/api/reports/inventory-value-by-category

# Record baseline metrics
# - Average response time
# - Requests per second
# - Error rate
# - Memory usage
# - CPU usage
```

---

## Support & Maintenance

### Regular Maintenance Tasks

**Daily:**
- Monitor health checks
- Review error logs
- Check disk space

**Weekly:**
- Review performance metrics
- Check for security updates
- Verify backups are working

**Monthly:**
- Update dependencies
- Review and optimize queries
- Security scan
- Load testing

### Getting Help

- **Documentation**: See `/docs` folder
- **Logs**: Check `/app/logs` or `docker logs`
- **Health**: `curl http://localhost:8080/actuator/health`
- **Metrics**: `curl http://localhost:8080/actuator/metrics`

### Contact

- **GitHub Issues**: https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/issues
- **Email**: support@example.com
- **Slack**: #inventory-support

---

## Appendix

### Environment Variable Reference

See `.env.example` for complete list with descriptions.

### Port Reference

| Port | Service | Purpose |
|------|---------|---------|
| 8080 | Application | HTTP API |
| 8443 | Application | HTTPS (if configured) |
| 5432 | PostgreSQL | Database |
| 5050 | PgAdmin | Database admin (tools profile) |
| 9090 | Prometheus | Metrics |
| 3000 | Grafana | Dashboards |
| 5601 | Kibana | Log viewing |

### Useful Commands

```bash
# Docker
docker-compose ps                    # Check status
docker-compose logs -f app           # Follow logs
docker-compose restart app           # Restart service
docker-compose down -v               # Stop and remove volumes
docker system prune -a               # Clean up Docker

# Database
docker-compose exec postgres psql -U inventory inventorydb
docker-compose exec postgres pg_dump -U inventory inventorydb > backup.sql

# Health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics

# Performance
docker stats                         # Resource usage
top -p $(pgrep java)                 # CPU usage
```

---

**Document Version:** 1.0.0
**Last Updated:** 2024-12-13
**Maintained By:** DevOps Team
