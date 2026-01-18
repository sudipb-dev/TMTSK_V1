#!/bin/bash
# TMTSK Microservices Build and Deployment Script

set -e

echo "=========================================="
echo "TMTSK Microservices Build Script"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}Maven is not installed. Please install Maven.${NC}"
    exit 1
fi

echo -e "${YELLOW}Step 1: Cleaning project...${NC}"
mvn clean

echo -e "${YELLOW}Step 2: Building parent POM and common module...${NC}"
mvn -pl common install -DskipTests

echo -e "${YELLOW}Step 3: Building API Gateway...${NC}"
mvn -pl api-gateway clean package -DskipTests

echo -e "${YELLOW}Step 4: Building Login Service...${NC}"
mvn -pl login-service clean package -DskipTests

echo -e "${YELLOW}Step 5: Building Master Service...${NC}"
mvn -pl master-service clean package -DskipTests

echo -e "${YELLOW}Step 6: Building Admin Service...${NC}"
mvn -pl admin-service clean package -DskipTests

echo ""
echo -e "${GREEN}=========================================="
echo "Build Completed Successfully!"
echo "==========================================${NC}"
echo ""
echo "Built artifacts:"
echo "  - api-gateway/target/api-gateway-1.0.0.jar"
echo "  - login-service/target/login-service-1.0.0.jar"
echo "  - master-service/target/master-service-1.0.0.jar"
echo "  - admin-service/target/admin-service-1.0.0.jar"
echo ""
echo "Next steps:"
echo "  1. Create databases using database setup script"
echo "  2. Run services individually or use startup script"
echo ""
