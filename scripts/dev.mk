# dev.mk — Standardized TDD/BDD targets for Java backend
# Include from root Makefile: include dev.mk

SHELL := /bin/bash
MAVEN := ./mvnw
MAVEN_OPTS ?= -q -f backend/pom.xml
MAIN_MODULE ?= insurance-policy
APP_MODULE ?= app

-include dev-local.mk

.DEFAULT_GOAL := help

.PHONY: help compile compile-tests test-unit test-domain test-application test-exposition test-bdd test-bdd-wip test-repository test-all verify test-frontend test-frontend-bdd stop start start-dev start-backend start-frontend clean

## --- Build ---

compile: ## Compile le backend (sans tests)
	$(MAVEN) compile $(MAVEN_OPTS)

compile-tests: ## Compile le backend + les tests
	$(MAVEN) test-compile $(MAVEN_OPTS)

## --- Tests backend ---

test-unit: ## Tests unitaires (hors Cucumber)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='!features.**' -DfailIfNoTests=false

test-domain: ## Tests BDD couche domain (logique pure)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='features.*.domain.**'

test-application: ## Tests BDD couche application (Spring context)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='features.*.application.**'

test-exposition: ## Tests BDD couche exposition (HTTP + sécurité)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='features.*.exposition.**'

test-bdd: ## Tests BDD backend (3 couches)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='features.**'

test-bdd-wip: ## Tests BDD tagués @wip uniquement
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dcucumber.filter.tags='@wip'

test-repository: ## Tests infrastructure (JdbcTest)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE) -Dtest='**/*RepositoryTest'

test-all: ## Tous les tests backend (BDD + ArchUnit)
	$(MAVEN) test $(MAVEN_OPTS) -pl $(MAIN_MODULE)

verify: ## Compile + tous les tests backend
	$(MAVEN) verify $(MAVEN_OPTS)

## --- Tests frontend ---

test-frontend: ## Compile TypeScript + build Vite
	cd frontend && npx tsc --noEmit && npx vite build

test-frontend-bdd: ## Tests BDD frontend (Cucumber.js + Playwright)
	cd frontend && npm run test:bdd

## --- Lancement ---

start: ## Démarrer tout via Docker (Axon Server + Keycloak + backend + frontend)
	scripts/start-local.sh

start-dev: ## Démarrer backend + frontend sans Docker (processus locaux)
	@echo "Starting backend (Spring Boot) and frontend (Vite)..."
	@$(MAVEN) spring-boot:run $(MAVEN_OPTS) -pl $(APP_MODULE) &
	@cd frontend && npm run dev &
	@echo ""
	@echo "Backend:  http://localhost:8080/api/insurance-policies"
	@echo "Frontend: http://localhost:5175"
	@echo "Use 'make stop' to stop all processes."

start-backend: ## Démarrer le backend seul (Spring Boot, sans Docker)
	$(MAVEN) spring-boot:run $(MAVEN_OPTS) -pl $(APP_MODULE)

start-frontend: ## Démarrer le frontend seul (Vite dev server)
	cd frontend && npm run dev

stop: ## Arrêter tout (Docker + processus locaux)
	@docker compose down --remove-orphans 2>/dev/null || true
	@pid=$$(lsof -ti :8080 -sTCP:LISTEN 2>/dev/null) && kill $$pid 2>/dev/null && echo "Stopped backend (pid $$pid)" || true
	@pid=$$(lsof -ti :5173 -sTCP:LISTEN 2>/dev/null) && kill $$pid 2>/dev/null && echo "Stopped Vite dev server (pid $$pid)" || true
	@pid=$$(lsof -ti :5175 -sTCP:LISTEN 2>/dev/null) && kill $$pid 2>/dev/null && echo "Stopped frontend Docker (pid $$pid)" || true

## --- Nettoyage ---

clean: ## Nettoyer (Maven clean + node_modules + dist + reports)
	$(MAVEN) clean $(MAVEN_OPTS) -Pe2e
	rm -rf frontend/node_modules frontend/dist frontend/test-results frontend/e2e/reports

## --- Aide ---

help: ## Afficher cette aide
	@echo ""
	@echo "  Insurance Policy — Targets disponibles"
	@echo "  ======================================="
	@echo ""
	@grep -hE '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-20s\033[0m %s\n", $$1, $$2}'
	@echo ""
