# Status Badges Configuration

## Overview

This document provides badge configurations for displaying project status in your README.md.

## Available Badges

### CI/CD Status

**GitHub Actions CI:**
```markdown
![CI/CD Pipeline](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/actions/workflows/ci.yml/badge.svg)
```

**GitHub Actions CD:**
```markdown
![CD Pipeline](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/actions/workflows/cd.yml/badge.svg)
```

### Code Quality

**Codecov:**
```markdown
[![codecov](https://codecov.io/gh/YOUR_USERNAME/aditi-vibe-code-demo/branch/main/graph/badge.svg)](https://codecov.io/gh/YOUR_USERNAME/aditi-vibe-code-demo)
```

**SonarCloud Quality Gate:**
```markdown
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=alert_status)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
```

**SonarCloud Coverage:**
```markdown
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=coverage)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
```

**SonarCloud Maintainability:**
```markdown
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=sqale_rating)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
```

### Security

**Security Rating:**
```markdown
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=security_rating)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
```

**Vulnerabilities:**
```markdown
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=vulnerabilities)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
```

### Project Info

**License:**
```markdown
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
```

**Java Version:**
```markdown
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
```

**Spring Boot:**
```markdown
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
```

**Docker:**
```markdown
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://hub.docker.com/)
```

### Release Info

**Latest Release:**
```markdown
[![GitHub release](https://img.shields.io/github/v/release/YOUR_USERNAME/aditi-vibe-code-demo)](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/releases)
```

**GitHub Stars:**
```markdown
[![GitHub stars](https://img.shields.io/github/stars/YOUR_USERNAME/aditi-vibe-code-demo)](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/stargazers)
```

**GitHub Forks:**
```markdown
[![GitHub forks](https://img.shields.io/github/forks/YOUR_USERNAME/aditi-vibe-code-demo)](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/network)
```

**GitHub Issues:**
```markdown
[![GitHub issues](https://img.shields.io/github/issues/YOUR_USERNAME/aditi-vibe-code-demo)](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/issues)
```

## Complete Badge Section for README.md

Copy this template to your README.md (replace `YOUR_USERNAME`):

```markdown
# Inventory Management System

![CI/CD Pipeline](https://github.com/YOUR_USERNAME/aditi-vibe-code-demo/actions/workflows/ci.yml/badge.svg)
[![codecov](https://codecov.io/gh/YOUR_USERNAME/aditi-vibe-code-demo/branch/main/graph/badge.svg)](https://codecov.io/gh/YOUR_USERNAME/aditi-vibe-code-demo)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=alert_status)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=YOUR_USERNAME_inventory-management&metric=security_rating)](https://sonarcloud.io/dashboard?id=YOUR_USERNAME_inventory-management)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://hub.docker.com/)
```

## Setup Instructions

### 1. GitHub Actions Badges

These work automatically once you push the workflow files to your repository.

### 2. Codecov Setup

1. Sign up at [codecov.io](https://codecov.io) with your GitHub account
2. Add your repository
3. Get the upload token
4. Add it to GitHub Secrets as `CODECOV_TOKEN`:
   - Go to: Settings → Secrets and variables → Actions → New repository secret
   - Name: `CODECOV_TOKEN`
   - Value: Your token from Codecov

### 3. SonarCloud Setup

1. Sign up at [sonarcloud.io](https://sonarcloud.io) with your GitHub account
2. Create a new project
3. Get the token
4. Add it to GitHub Secrets as `SONAR_TOKEN`:
   - Go to: Settings → Secrets and variables → Actions → New repository secret
   - Name: `SONAR_TOKEN`
   - Value: Your token from SonarCloud
5. Update the organization and project key in `ci.yml`:
   ```yaml
   -Dsonar.projectKey=YOUR_USERNAME_inventory-management
   -Dsonar.organization=YOUR_USERNAME
   ```

### 4. Update URLs

Replace `YOUR_USERNAME` with your actual GitHub username in:
- All badge URLs
- README.md
- ci.yml workflow file (SonarCloud configuration)

## Custom Badges

You can create custom badges using [shields.io](https://shields.io/):

```markdown
![Custom](https://img.shields.io/badge/custom-badge-color.svg)
```

## Testing Badges Locally

Before pushing, you can test badge URLs:
1. Replace `YOUR_USERNAME` with your GitHub username
2. Copy URL to browser
3. Verify the badge loads correctly

## Badge Display Tips

### Horizontal Layout
```markdown
![Badge1](url) ![Badge2](url) ![Badge3](url)
```

### Vertical Layout
```markdown
![Badge1](url)
![Badge2](url)
![Badge3](url)
```

### Grouped Layout
```markdown
**Build Status:**
![CI](url) ![CD](url)

**Code Quality:**
![Quality](url) ![Coverage](url)

**Security:**
![Security](url) ![Vulnerabilities](url)
```

## Troubleshooting

### Badge Not Showing

1. **Check workflow file exists**: `.github/workflows/ci.yml`
2. **Verify workflow name**: Must match exactly in badge URL
3. **Check branch**: Default branch must be `main` or update badge URL
4. **Wait for first run**: Badges appear after first workflow execution

### Badge Shows "Unknown"

1. **Workflow hasn't run**: Push a commit to trigger it
2. **Workflow failed**: Check Actions tab for errors
3. **Wrong branch**: Specify correct branch in badge URL

### SonarCloud Badge Not Working

1. **Project not set up**: Complete SonarCloud setup
2. **Token not configured**: Add `SONAR_TOKEN` to GitHub Secrets
3. **Organization/project mismatch**: Update identifiers in workflow
4. **First analysis needed**: Wait for first SonarCloud scan to complete

## Examples

See these projects for badge inspiration:
- https://github.com/spring-projects/spring-boot
- https://github.com/eugenp/tutorials
- https://github.com/codecentric/spring-boot-admin
