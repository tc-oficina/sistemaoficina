.DEFAULT_GOAL := help

.PHONY: help up up-d down down-v logs db-up db-down dev run build jar test test-integration test-all coverage clean

help: ## Lista todos os comandos disponíveis
	@grep -E '^[a-zA-Z0-9_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'

up: ## Sobe banco de dados e API via Docker Compose (com build)
	docker compose up --build

up-d: ## Sobe banco de dados e API em segundo plano
	docker compose up --build -d

down: ## Para e remove os containers
	docker compose down

down-v: ## Para os containers e apaga os volumes do banco (reseta os dados)
	docker compose down -v

logs: ## Acompanha os logs dos containers
	docker compose logs -f

db-up: ## Sobe apenas o PostgreSQL em segundo plano
	docker compose up -d database

db-down: ## Para o container do PostgreSQL
	docker compose stop database

dev: db-up run ## Sobe o PostgreSQL e executa a API localmente (perfil local)

run: ## Executa a API localmente com o perfil local (requer banco ativo)
	./gradlew bootRun --args='--spring.profiles.active=local'

build: ## Compila o projeto e executa os testes
	./gradlew build

jar: ## Gera apenas o JAR executável (sem rodar testes)
	./gradlew bootJar

test: ## Executa apenas os testes unitários (sem banco/Docker)
	./gradlew test

test-integration: ## Executa os testes de integração (sobe Postgres 16 via Testcontainers)
	./gradlew integrationTest

test-all: ## Executa testes unitários e de integração
	./gradlew test integrationTest

coverage: ## Roda todos os testes e gera o relatório de cobertura (build/reports/jacoco/test/html/index.html)
	./gradlew test integrationTest jacocoTestReport

clean: ## Limpa os artefatos de build
	./gradlew clean
