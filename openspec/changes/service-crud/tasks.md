# Tasks

## 1. Subset 1 — Domínio e Testes Unitários

- [x] 1.1 Criar `ServiceItemExceptions.kt` em `domain/exception/`
- [x] 1.2 Implementar `ServiceItem` e o contrato `ServiceItemRepository`, com `ServiceItemTest`

## 2. Subset 2 — Migration, Persistência JPA e Testes de Integração

- [x] 2.1 Criar `003-create-service-items-table.yaml` e registrá-lo em `db.changelog-master.yaml`
- [x] 2.2 Implementar entidade, repositório JPA, mapper e `ServiceItemRepositoryImpl`, com `ServiceItemRepositoryIntegrationTest`

## 3. Subset 3 — Aplicação e Testes Unitários

- [x] 3.1 Criar `ServiceItemCommands.kt` e `ServiceItemAppService`, com `ServiceItemAppServiceTest` usando repositório fake

## 4. Subset 4 — Web, Swagger e Testes de Integração

- [x] 4.1 Implementar `ServiceItemWebDtos.kt` e `ServiceItemController` (`/api/services`), com `ServiceItemControllerIntegrationTest`

## 5. Subset 5 — Documentação e Verificação Final

- [x] 5.1 Criar `docs/fluxos/crud-servicos.md` e atualizar os documentos de `docs/ddd/`
- [x] 5.2 Executar `./gradlew test integrationTest` com todos os testes passando e cobertura >= 80%
