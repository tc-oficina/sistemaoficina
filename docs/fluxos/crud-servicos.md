# Fluxo: CRUD de Serviços

Bounded Context **Cadastro**. Catálogo de serviços oferecidos pela oficina (ex.: troca de óleo, alinhamento), seguindo a Onion Architecture ([estrutura-onion.md](../arquitetura/estrutura-onion.md)).

> No código o agregado se chama `ServiceItem`, para não confundir com `@Service` e os `*AppService`.

## Sequência (criação)

```mermaid
sequenceDiagram
    Administrativo->>ServiceItemController: POST /api/services
    ServiceItemController->>ServiceItemAppService: create(command)
    ServiceItemAppService->>ServiceItem: create(...) valida nome, descrição e preço
    ServiceItemAppService->>ServiceItemRepository: findByName(name)
    ServiceItemAppService->>ServiceItemRepository: save(serviceItem)
    ServiceItemController-->>Administrativo: 201 Created + Location
```

## Regras

- **Campos**: `name` obrigatório (máx. 100 caracteres), `description` opcional (máx. 500) e `price` obrigatório, maior que zero, com até 8 dígitos inteiros e 2 casas decimais. Inválido → `400`.
- **Unicidade global**: o nome é único sem diferenciar maiúsculas/minúsculas, incluindo serviços inativos (índice `uk_service_items_name`) → `409`.
- **Soft delete**: `DELETE` marca `active = false`; consulta, listagem, `PUT` e `DELETE` só enxergam ativos (inexistente/inativo → `404`).
- **Filtro**: `?name=` (contém, case-insensitive; em branco = ausente).

## Endpoints

| Método | Caminho | Sucesso | Erros |
|---|---|---|---|
| POST | `/api/services` | 201 | 400, 409 |
| GET | `/api/services` | 200 | — |
| GET | `/api/services/{id}` | 200 | 400, 404 |
| PUT | `/api/services/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/services/{id}` | 204 | 400, 404 |

Erros seguem `ProblemDetail` (RFC 9457), via `GlobalExceptionHandler`. Documentação: `/v3/api-docs` e `/swagger-ui.html`.
