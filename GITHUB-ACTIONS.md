# GitHub Actions CI/CD Guide

## Overview

This project includes a comprehensive CI/CD pipeline using GitHub Actions that automates building, testing, security scanning, and deployment.

## Workflows

### 1. CI/CD Pipeline (`.github/workflows/ci.yml`)

**Triggers:**
- Push to `main` or `develop` branch
- Pull requests to `main` or `develop`
- Manual trigger via GitHub UI

**Jobs:**

#### Job 1: Build & Test
- ✅ Checkout code
- ✅ Set up Java 17
- ✅ Cache Maven dependencies
- ✅ Run tests with JaCoCo coverage
- ✅ Upload test results
- ✅ Publish test report
- ✅ Upload coverage to Codecov
- ✅ Build application JAR
- ✅ Upload JAR artifact

**Duration:** ~3-5 minutes

#### Job 2: Security Scan
- ✅ OWASP Dependency Check (CVE scanning)
- ✅ Trivy vulnerability scanner (filesystem)
- ✅ CodeQL analysis (code security)
- ✅ Upload results to GitHub Security tab

**Duration:** ~5-8 minutes

#### Job 3: Docker Build
- ✅ Build multi-stage Docker image
- ✅ Push to GitHub Container Registry
- ✅ Multi-platform build (amd64, arm64)
- ✅ Scan Docker image with Trivy
- ✅ Tag with multiple strategies

**Duration:** ~4-6 minutes

#### Job 4: Integration Tests
- ✅ Run with PostgreSQL service container
- ✅ Execute integration test suite
- ✅ Upload test results

**Duration:** ~3-4 minutes

#### Job 5: Code Quality
- ✅ SonarCloud analysis
- ✅ Code coverage metrics
- ✅ Code smells detection
- ✅ Maintainability rating

**Duration:** ~2-3 minutes

**Total Pipeline Duration:** ~15-25 minutes

### 2. CD Pipeline (`.github/workflows/cd.yml`)

**Triggers:**
- Push tags matching `v*.*.*` (e.g., v1.0.0)
- Successful completion of CI workflow
- Manual trigger with environment selection

**Jobs:**

#### Deploy to Staging
- Triggered on successful CI completion
- Runs smoke tests
- Updates staging environment

#### Deploy to Production
- Triggered on version tags
- Requires manual approval
- Creates GitHub release
- Runs production smoke tests

## Setup Instructions

### 1. Initial Repository Setup

```bash
# Navigate to project
cd aditi-vibe-code-demo

# Initialize git (if not already)
git init

# Add GitHub Actions files
git add .github/
git commit -m "Add CI/CD workflows"

# Create main branch
git branch -M main

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/aditi-vibe-code-demo.git

# Push to GitHub
git push -u origin main
```

### 2. Configure GitHub Secrets

Go to: **Settings → Secrets and variables → Actions → New repository secret**

Required secrets:

| Secret Name | Description | How to Get |
|-------------|-------------|------------|
| `CODECOV_TOKEN` | Codecov upload token | Sign up at [codecov.io](https://codecov.io), add repository |
| `SONAR_TOKEN` | SonarCloud token | Sign up at [sonarcloud.io](https://sonarcloud.io), create project |
| `GITHUB_TOKEN` | GitHub API token | Auto-provided, no setup needed |

Optional secrets (for deployment):

| Secret Name | Description |
|-------------|-------------|
| `DOCKER_HUB_USERNAME` | Docker Hub username |
| `DOCKER_HUB_TOKEN` | Docker Hub access token |
| `AWS_ACCESS_KEY_ID` | AWS credentials for deployment |
| `AWS_SECRET_ACCESS_KEY` | AWS secret key |
| `KUBE_CONFIG` | Kubernetes config for k8s deployment |

### 3. Enable GitHub Container Registry

1. Go to: **Settings → Packages**
2. Ensure packages are enabled
3. Set package visibility (public or private)

### 4. Configure SonarCloud

```bash
# Update ci.yml with your details
-Dsonar.projectKey=YOUR_USERNAME_inventory-management
-Dsonar.organization=YOUR_USERNAME
```

### 5. Set Up Branch Protection

Go to: **Settings → Branches → Add rule**

**Branch name pattern:** `main`

Enable:
- ✅ Require a pull request before merging
- ✅ Require status checks to pass before merging
  - Select: `Build & Test`, `Security Scan`, `Docker Build`
- ✅ Require branches to be up to date before merging
- ✅ Do not allow bypassing the above settings

## Workflow Files Structure

```
.github/
├── workflows/
│   ├── ci.yml                          # Main CI/CD pipeline
│   └── cd.yml                          # Deployment pipeline
└── dependency-check-suppressions.xml   # OWASP false positive suppressions
```

## Understanding the Pipeline

### Parallel vs Sequential Jobs

```
Build & Test (3-5 min)
    ↓
    ├─→ Security Scan (5-8 min) ─┐
    ├─→ Code Quality (2-3 min)   ├─→ All Complete
    └─→ Docker Build (4-6 min) ──┘
            ↓
    Integration Tests (3-4 min)
```

Jobs run in parallel where possible to minimize total duration.

### Caching Strategy

**Maven Dependencies:**
- Cache key: `${{ runner.os }}-maven-${{ hashFiles('**/pom.xml') }}`
- Restores if `pom.xml` unchanged
- Saves ~2-3 minutes per run

**Docker Layers:**
- Uses GitHub Actions cache
- Speeds up subsequent builds
- Saves ~3-5 minutes per build

**SonarCloud:**
- Caches analysis packages
- Speeds up code quality checks

## Viewing Workflow Results

### GitHub Actions Tab

1. Go to: **Actions** tab in repository
2. Click on a workflow run
3. View job details and logs

### Test Reports

- Test results appear as annotations on commits/PRs
- Coverage reports uploaded to Codecov
- Quality metrics on SonarCloud dashboard

### Security Findings

1. Go to: **Security** tab
2. Click: **Code scanning alerts**
3. View: Trivy and CodeQL findings

### Docker Images

1. Go to: **Packages** tab
2. View: Published Docker images
3. Download: Image versions

## Triggering Workflows

### Automatic Triggers

**Push to main/develop:**
```bash
git add .
git commit -m "Your changes"
git push origin main
```

**Pull Request:**
```bash
git checkout -b feature/new-feature
git add .
git commit -m "Add new feature"
git push origin feature/new-feature
# Create PR on GitHub
```

**Release:**
```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

### Manual Triggers

1. Go to: **Actions** tab
2. Select: Workflow
3. Click: **Run workflow**
4. Choose: Branch/parameters
5. Click: **Run workflow** button

## Customizing Workflows

### Change Java Version

Edit `ci.yml`:
```yaml
env:
  JAVA_VERSION: '17'  # Change to '11', '17', '21', etc.
```

### Add More Jobs

```yaml
new-job:
  name: New Job
  runs-on: ubuntu-latest
  needs: build-and-test  # Wait for this job

  steps:
    - name: Step 1
      run: echo "Custom step"
```

### Modify Build Commands

```yaml
- name: Custom Build
  run: |
    mvn clean install -P production
    mvn sonar:sonar
```

### Change Triggers

```yaml
on:
  push:
    branches: [main, develop, feature/*]
    paths-ignore: ['docs/**', '**.md']
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM
```

## Cost Optimization

### Free Tier Limits (GitHub)

- **Public repos:** Unlimited minutes
- **Private repos:** 2,000 minutes/month

### Optimization Tips

1. **Cache aggressively:** Dependencies, build artifacts
2. **Run conditionally:** Skip jobs for documentation changes
3. **Use `paths-ignore`:** Avoid unnecessary runs
4. **Cancel in-progress:** Use concurrency groups
5. **Self-hosted runners:** For private repos with high usage

### Example Cost Savings

```yaml
# Skip CI for documentation changes
on:
  push:
    paths-ignore:
      - '**.md'
      - 'docs/**'

# Cancel redundant runs
concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true
```

## Troubleshooting

### Workflow Not Triggering

**Issue:** Pushed code but workflow didn't run

**Solutions:**
1. Check trigger conditions in workflow file
2. Verify branch name matches (main vs master)
3. Check if path exclusions apply
4. Ensure workflow file is in `.github/workflows/`

### Test Failures

**Issue:** Tests pass locally but fail in CI

**Solutions:**
1. Check environment differences
2. Verify test dependencies
3. Review database/service configurations
4. Check timezone/locale issues
5. Ensure test data is included

### Docker Build Fails

**Issue:** Docker build fails in CI but works locally

**Solutions:**
1. Check Dockerfile multi-platform compatibility
2. Verify build context (files copied)
3. Review .dockerignore
4. Check available disk space
5. Increase timeout if needed

### Security Scan Failures

**Issue:** Security scans fail or report many vulnerabilities

**Solutions:**
1. Update dependencies: `mvn versions:use-latest-releases`
2. Add suppressions for false positives
3. Review and fix actual vulnerabilities
4. Set appropriate CVSS threshold

### Out of Memory

**Issue:** Build fails with OOM error

**Solutions:**
```yaml
env:
  MAVEN_OPTS: -Xmx2048m  # Increase heap
```

## Best Practices

1. ✅ **Keep workflows fast:** Use caching, parallel jobs
2. ✅ **Fail fast:** Run quick checks first (lint, compile)
3. ✅ **Clear naming:** Use descriptive job and step names
4. ✅ **Reusable workflows:** Extract common steps
5. ✅ **Secure secrets:** Never log or expose secrets
6. ✅ **Monitor costs:** Track action minutes usage
7. ✅ **Update regularly:** Keep actions versions current
8. ✅ **Test changes:** Verify workflow changes in branches
9. ✅ **Document:** Add comments for complex logic
10. ✅ **Review logs:** Check for warnings and issues

## Advanced Features

### Matrix Builds

Test multiple Java versions:
```yaml
strategy:
  matrix:
    java: [11, 17, 21]
steps:
  - uses: actions/setup-java@v4
    with:
      java-version: ${{ matrix.java }}
```

### Composite Actions

Reuse common steps:
```yaml
- uses: ./.github/actions/setup-build
```

### Scheduled Runs

Run nightly builds:
```yaml
on:
  schedule:
    - cron: '0 2 * * *'
```

### Manual Inputs

Parameterized workflow dispatch:
```yaml
on:
  workflow_dispatch:
    inputs:
      environment:
        type: choice
        options: [dev, staging, prod]
```

## Monitoring and Metrics

### View Workflow Insights

1. Go to: **Insights** → **Actions**
2. View:
   - Run duration trends
   - Success/failure rates
   - Most active workflows
   - Minutes used

### Set Up Notifications

1. Go to: **Settings** → **Notifications**
2. Configure:
   - Email on failures
   - Slack/Discord webhooks
   - Custom integrations

## Next Steps

1. ✅ Push workflows to GitHub
2. ✅ Configure required secrets
3. ✅ Enable branch protection
4. ✅ Add status badges to README
5. ✅ Monitor first workflow run
6. ✅ Review security findings
7. ✅ Optimize workflow timing
8. ✅ Set up deployment environments

## Resources

- **GitHub Actions Docs:** https://docs.github.com/en/actions
- **Marketplace:** https://github.com/marketplace?type=actions
- **Community:** https://github.community/c/actions
- **Examples:** https://github.com/actions/starter-workflows
