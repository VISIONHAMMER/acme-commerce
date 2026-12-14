SHELL := /bin/bash
.DEFAULT_GOAL := help

.PHONY: help build test test-backend test-frontend up down logs traffic reset-demo

help: ## Show the available targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F':.*## ' '{printf "  %-14s %s\n", $$1, $$2}'

.env:
	cp .env.example .env
	@echo "Created .env from .env.example; review it before going further."

build: ## Build the backend jars
	./mvnw -q -DskipTests package

test: test-backend test-frontend ## Run backend and frontend tests

test-backend:
	./mvnw -q test

test-frontend:
	cd web && { [ -d node_modules ] || npm ci --no-audit --no-fund; } && npm test

up: .env build ## Build and start the whole stack (waits until healthy)
	docker compose up -d --build --wait

down: ## Stop the stack
	docker compose --profile observability down

logs: ## Follow the logs of every service
	docker compose logs -f

traffic: .env ## Send storefront traffic for TRAFFIC_DURATION_SECONDS (FAULTS=on adds failing orders)
	./scripts/traffic.sh

reset-demo: ## Open a branch that restores the demo-baseline tag (see README)
	./scripts/reset-demo.sh
