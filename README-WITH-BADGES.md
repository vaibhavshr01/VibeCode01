# Inventory Management System

![CI/CD Pipeline](https://github.com/vaibhavshr01/VibeCode01/actions/workflows/ci.yml/badge.svg)
[![codecov](https://codecov.io/gh/vaibhavshr01/VibeCode01/branch/main/graph/badge.svg)](https://codecov.io/gh/vaibhavshr01/VibeCode01)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=vaibhavshr01_VibeCode01&metric=alert_status)](https://sonarcloud.io/dashboard?id=vaibhavshr01_VibeCode01)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=vaibhavshr01_VibeCode01&metric=security_rating)](https://sonarcloud.io/dashboard?id=vaibhavshr01_VibeCode01)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://hub.docker.com/)

A modern, production-ready inventory management system built with Spring Boot, featuring comprehensive reporting APIs, real-time dashboard, and complete CI/CD pipeline.

## ✨ Features

### Backend
- 🚀 **REST API** - 4 reporting endpoints with JPQL aggregations
- 📊 **Business Intelligence** - Category values, low stock alerts, warehouse utilization, top products
- 🔍 **Data Validation** - Spring Validation with comprehensive error handling
- 💾 **Database Support** - H2 (development) and PostgreSQL (production)
- 🧪 **Testing** - 17 integration tests with 50%+ code coverage

### Frontend
- 📱 **Interactive Dashboard** - Real-time data visualization
- 📈 **Chart.js Integration** - Bar charts for inventory and utilization metrics
- 🎨 **Bootstrap 5** - Responsive, mobile-friendly design
- 🔄 **Auto-refresh** - Live data updates every 30 seconds
- 🎯 **Color-coded Alerts** - Visual indicators for stock levels

### DevOps
- 🐳 **Docker** - Multi-stage builds for optimized images (~200MB)
- 🔧 **Docker Compose** - Development and production configurations
- ⚙️ **GitHub Actions** - Complete CI/CD pipeline
- 🔒 **Security Scanning** - OWASP, Trivy, CodeQL
- 📦 **Container Registry** - GitHub Container Registry integration

## 🚀 Quick Start

### Local Development

```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/aditi-vibe-code-demo.git
cd aditi-vibe-code-demo

# Run with Maven
mvn spring-boot:run

# Or run with Docker
docker-compose up
```

Access the application:
- **Dashboard:** http://localhost:8080
- **API Docs:** See [API_REFERENCE.md](API_REFERENCE.md)

### Production Deployment

```bash
# Build Docker image
docker build -t inventory-management:latest .

# Run with PostgreSQL
docker-compose --profile production up -d

# Or use provided scripts
.\docker-build.ps1  # Windows
./docker-build.sh   # Linux/Mac
```

## 📚 Documentation

- **[API Reference](API_REFERENCE.md)** - REST API endpoints and examples
- **[Architecture](ARCHITECTURE.md)** - System design and patterns
- **[Docker Guide](DOCKER.md)** - Container deployment instructions
- **[Docker Compose](DOCKER-COMPOSE.md)** - Multi-container setup
- **[GitHub Actions](GITHUB-ACTIONS.md)** - CI/CD pipeline details
- **[Badges Setup](BADGES.md)** - Status badge configuration

## 🏗️ Architecture

```
┌─────────────────────────────────────────┐
│          Frontend (Bootstrap)           │
│  Dashboard with Charts & Real-time Data │
└────────────────┬────────────────────────┘
                 │ REST API
┌────────────────┴────────────────────────┐
│      Spring Boot Application            │
│  ┌──────────────────────────────────┐   │
│  │  Controllers (REST endpoints)    │   │
│  └──────────────┬───────────────────┘   │
│  ┌──────────────┴───────────────────┐   │
│  │  Services (Business Logic)       │   │
│  └──────────────┬───────────────────┘   │
│  ┌──────────────┴───────────────────┐   │
│  │  Repositories (Data Access)      │   │
│  └──────────────┬───────────────────┘   │
└─────────────────┴─────────────────────┬─┘
                                        │
┌───────────────────────────────────────┴─┐
│  Database (H2 / PostgreSQL)             │
│  Products, Categories, Warehouses, Stock│
└─────────────────────────────────────────┘
```

## 🔧 Tech Stack

**Backend:**
- Java 17
- Spring Boot 3.2
- Spring Data JPA
- Hibernate
- Maven

**Frontend:**
- HTML5/CSS3/JavaScript
- Bootstrap 5.3
- Chart.js 4.4
- Responsive design

**Database:**
- H2 (development)
- PostgreSQL 15 (production)

**DevOps:**
- Docker & Docker Compose
- GitHub Actions
- JaCoCo (code coverage)
- OWASP Dependency Check
- Trivy (security scanning)
- SonarCloud (code quality)

## 🧪 Testing

```bash
# Run unit tests
mvn test

# Run with coverage
mvn test jacoco:report

# Run integration tests
mvn verify -Pintegration-tests

# Run specific test
mvn test -Dtest=ReportingControllerIntegrationTest
```

**Test Coverage:** 50%+ line coverage (enforced by JaCoCo)

## 📊 API Endpoints

### Reporting APIs

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/reports/inventory-value-by-category` | GET | Total inventory value grouped by category |
| `/api/reports/low-stock-alerts` | GET | Products below reorder level |
| `/api/reports/warehouse-utilization` | GET | Warehouse capacity metrics |
| `/api/reports/top-products?limit=N` | GET | Top N products by quantity |

### CRUD APIs

| Endpoint | Methods | Description |
|----------|---------|-------------|
| `/api/products` | GET, POST, PUT, DELETE | Product management |
| `/api/categories` | GET, POST, PUT, DELETE | Category management |
| `/api/warehouses` | GET, POST, PUT, DELETE | Warehouse management |
| `/api/stock` | GET, POST, PUT, DELETE | Stock management |

See [API_REFERENCE.md](API_REFERENCE.md) for detailed examples.

## 🐳 Docker

### Build

```bash
docker build -t inventory-management:latest .
```

### Run

```bash
# Development (H2)
docker-compose up

# Production (PostgreSQL)
docker-compose --profile production up -d

# With database tools
docker-compose --profile production --profile tools up -d
```

Image size: **~200MB** (multi-stage build optimization)

## ⚙️ CI/CD Pipeline

### Automated Workflows

**On Push/PR:**
1. ✅ Build & Test (3-5 min)
2. ✅ Security Scan (5-8 min)
3. ✅ Docker Build (4-6 min)
4. ✅ Integration Tests (3-4 min)
5. ✅ Code Quality (2-3 min)

**Total Duration:** ~15-25 minutes

### Security Scanning
- OWASP Dependency Check (CVE scanning)
- Trivy (container vulnerabilities)
- CodeQL (static code analysis)

### Code Quality
- JaCoCo coverage reports
- SonarCloud analysis
- Automated PR checks

See [GITHUB-ACTIONS.md](GITHUB-ACTIONS.md) for setup instructions.

## 🔒 Security

- ✅ Non-root Docker containers
- ✅ Automated vulnerability scanning
- ✅ Dependency updates monitoring
- ✅ Input validation
- ✅ SQL injection prevention (JPA)
- ✅ CORS configuration
- ✅ Security headers

## 📈 Performance

- ✅ Database-side aggregations
- ✅ JPA query optimization
- ✅ Connection pooling
- ✅ Docker layer caching
- ✅ Maven dependency caching
- ✅ G1GC for low-latency

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

All PRs require:
- ✅ Tests passing
- ✅ Security scans clean
- ✅ Code coverage ≥50%
- ✅ Code review approval

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- Chart.js for visualization library
- Docker for containerization
- GitHub Actions for CI/CD platform

## 📞 Support

- **Documentation:** See `/docs` folder
- **Issues:** [GitHub Issues](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/issues)
- **Discussions:** [GitHub Discussions](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/discussions)

---

**Made with ❤️ by [Your Name]**
