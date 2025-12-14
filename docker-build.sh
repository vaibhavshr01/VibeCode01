#!/bin/bash

# ================================
# Docker Build Script (Bash)
# ================================
# Builds the Docker image for Inventory Management System
# Usage: ./docker-build.sh [TAG] [OPTIONS]
# Example: ./docker-build.sh 1.0.0 --no-cache
# ================================

set -e  # Exit on error

# Configuration
IMAGE_NAME="inventory-management"
TAG="${1:-latest}"
FULL_TAG="${IMAGE_NAME}:${TAG}"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
GRAY='\033[0;37m'
NC='\033[0m' # No Color

echo -e "${CYAN}================================${NC}"
echo -e "${CYAN}Docker Build Script${NC}"
echo -e "${CYAN}================================${NC}"
echo ""

# Check if Docker is running
echo -e "${YELLOW}Checking Docker...${NC}"
if ! docker version > /dev/null 2>&1; then
    echo -e "${RED}✗ Docker is not running or not installed${NC}"
    echo -e "${RED}Please start Docker and try again${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Docker is running${NC}"
echo ""

# Check if Dockerfile exists
if [ ! -f "Dockerfile" ]; then
    echo -e "${RED}✗ Dockerfile not found in current directory${NC}"
    echo -e "${RED}Please run this script from the project root${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Dockerfile found${NC}"
echo ""

# Build command
echo -e "${YELLOW}Building Docker image: ${FULL_TAG}${NC}"
echo -e "${CYAN}================================${NC}"

BUILD_ARGS="build -t ${FULL_TAG}"

# Add additional arguments
shift  # Remove first argument (TAG)
for arg in "$@"; do
    BUILD_ARGS="${BUILD_ARGS} ${arg}"
done

BUILD_ARGS="${BUILD_ARGS} ."

echo -e "${GRAY}Command: docker ${BUILD_ARGS}${NC}"
echo ""

# Execute build
START_TIME=$(date +%s)

if docker $BUILD_ARGS; then
    END_TIME=$(date +%s)
    DURATION=$((END_TIME - START_TIME))
    MINUTES=$((DURATION / 60))
    SECONDS=$((DURATION % 60))

    echo ""
    echo -e "${GREEN}================================${NC}"
    echo -e "${GREEN}✓ Build successful!${NC}"
    echo -e "${GREEN}================================${NC}"
    echo -e "${CYAN}Image: ${FULL_TAG}${NC}"
    echo -e "${CYAN}Build time: ${MINUTES}m ${SECONDS}s${NC}"
    echo ""

    # Get image size
    IMAGE_SIZE=$(docker images ${IMAGE_NAME} --format "{{.Size}}" | head -n1)
    echo -e "${CYAN}Image size: ${IMAGE_SIZE}${NC}"
    echo ""

    echo -e "${YELLOW}Next steps:${NC}"
    echo -e "  Run:    ${NC}docker run -p 8080:8080 --name inventory-app ${FULL_TAG}"
    echo -e "  Logs:   ${NC}docker logs -f inventory-app"
    echo -e "  Access: ${NC}http://localhost:8080"
else
    echo ""
    echo -e "${RED}✗ Build failed${NC}"
    exit 1
fi
