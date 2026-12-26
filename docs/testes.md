# Testes e Cobertura

## Ferramentas

| Ferramenta | Uso |
|---|---|
| JUnit 5 + `kotlin-test` | Estrutura e asserções dos testes |
| MockK | Mocks/stubs em testes unitários (idiomático em Kotlin) |
| Testcontainers (Postgres 16) | Banco real nos testes de integração |
| JaCoCo | Relatório e verificação de cobertura (mínimo de 80%) |

## Tipos de teste

- **Unitários**: qualquer teste em `src/test` sem a anotação `@IntegrationTest`. Não usam banco nem Docker.
- **Integração**: classes anotadas com `@IntegrationTest` (tag `integration`). Sobem o contexto Spring e um Postgres via Testcontainers — exigem Docker rodando.

## Comandos

| Comando | O que faz |
|---|---|
| `make test` / `./gradlew test` | Apenas testes unitários |
| `make test-integration` / `./gradlew integrationTest` | Apenas testes de integração |
| `make test-all` | Unitários + integração |
| `make coverage` | Todos os testes + relatório em `build/reports/jacoco/test/html/index.html` |
| `./gradlew jacocoTestCoverageVerification` | Roda todos os testes e falha se a cobertura ficar abaixo de 80% |

## CI

O workflow [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) roda em todo pull request para `main` (e em pushes na `main`): testes unitários, testes de integração, relatório de cobertura e verificação do mínimo de 80% (o CI falha se ficar abaixo). DTOs e entidades JPA não entram no cálculo. Os relatórios ficam disponíveis como artefato `relatorios-testes` na execução do workflow.

## Relatório de cobertura

_A preencher: relatório (>= 80% nos domínios críticos)._
