#!/usr/bin/env bash
set -euo pipefail

BLUE='\033[1;34m'
GREEN='\033[1;32m'
YELLOW='\033[1;33m'
CYAN='\033[1;36m'
NC='\033[0m'

echo ""
echo -e "${BLUE}=== Insurance Policy — Local Dev ===${NC}"
echo ""

# --- 1. Build backend ---
echo -e "${YELLOW}[1/7] Building backend...${NC}"
mvn install -DskipTests -q -f backend/pom.xml

# --- 2. Build backend Docker image ---
echo -e "${YELLOW}[2/7] Building backend Docker image...${NC}"
docker build -t insurance-policy:latest -f backend/Dockerfile backend -q

# --- 3. Build frontend Docker image ---
echo -e "${YELLOW}[3/7] Building frontend Docker image...${NC}"
docker compose build frontend -q

# --- 4. Start all containers ---
echo -e "${YELLOW}[4/7] Starting containers...${NC}"
docker compose down --remove-orphans 2>/dev/null || true
docker compose up -d

# --- 5. Wait for Axon Server ---
echo -ne "${YELLOW}[5/7] Waiting for Axon Server"
for i in $(seq 1 30); do
    if curl -sf http://localhost:8024/actuator/health > /dev/null 2>&1; then
        echo ""
        break
    fi
    echo -n "."
    sleep 1
done

if ! curl -sf http://localhost:8024/actuator/health > /dev/null 2>&1; then
    echo ""
    echo -e "${YELLOW}Axon Server not ready after 30s — check: docker logs axonserver${NC}"
    exit 1
fi

# --- 6. Wait for Keycloak readiness ---
echo -ne "${YELLOW}[6/7] Waiting for Keycloak"
for i in $(seq 1 60); do
    if curl -sf http://localhost:8280/realms/insurance-policy > /dev/null 2>&1; then
        echo ""
        break
    fi
    echo -n "."
    sleep 1
done

if ! curl -sf http://localhost:8280/realms/insurance-policy > /dev/null 2>&1; then
    echo ""
    echo -e "${YELLOW}Keycloak not ready after 60s — check: docker logs keycloak${NC}"
    exit 1
fi

# --- 7. Wait for backend readiness ---
echo -ne "${YELLOW}[7/7] Waiting for backend"
for i in $(seq 1 30); do
    if curl -sf http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo ""
        break
    fi
    echo -n "."
    sleep 1
done

if ! curl -sf http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo ""
    echo -e "${YELLOW}Backend not ready after 30s — check: docker logs insurance-policy${NC}"
    exit 1
fi

# --- Summary ---
echo ""
echo -e "${GREEN}=== Ready! ===${NC}"
echo ""
echo -e "${CYAN}Axon Server${NC}"
echo -e "  Dashboard:   http://localhost:8024"
echo -e "  gRPC:        localhost:8124"
echo ""
echo -e "${CYAN}Keycloak${NC}"
echo -e "  Console:     http://localhost:8280 (admin/admin)"
echo -e "  Realm:       insurance-policy"
echo ""
echo -e "${CYAN}Frontend${NC}"
echo -e "  URL:         http://localhost:5175"
echo ""
echo -e "${CYAN}Backend (REST API)${NC}"
echo -e "  API base:    http://localhost:8080/api/insurance-policies"
echo -e "  Swagger UI:  http://localhost:8080/swagger-ui.html"
echo -e "  OpenAPI doc: http://localhost:8080/v3/api-docs"
echo -e "  Health:      http://localhost:8080/actuator/health"
echo ""
echo -e "${CYAN}Utilisateurs de test${NC}"
echo -e "  admin/admin             (ADMIN)"
echo -e "  underwriter/underwriter (UNDERWRITER)"
echo -e "  reader/reader           (READER)"
echo ""
echo -e "${CYAN}Useful commands${NC}"
echo -e "  make test-bdd             Run backend BDD tests (unit)"
echo -e "  make test-all             Run all backend tests"
echo -e "  mvn test -pl e2e          Run e2e tests against running backend"
echo -e "  docker logs -f axonserver             Follow Axon Server logs"
echo -e "  docker logs -f keycloak               Follow Keycloak logs"
echo -e "  docker logs -f insurance-policy       Follow backend logs"
echo -e "  make stop                 Stop all containers"
echo ""
