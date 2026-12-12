# Fluxo: CRUD de Clientes

Bounded Context **Cadastro**. Implementação seguindo a Onion Architecture ([estrutura-onion.md](../arquitetura/estrutura-onion.md)).

## Arquitetura

```mermaid
flowchart LR
    web["web: CustomerController / GlobalExceptionHandler"] --> app["application: CustomerAppService"]
    app --> dom["domain: Customer, Document, CustomerRepository"]
    infra["infrastructure: CustomerRepositoryImpl (JPA)"] --> dom
    app -. "porta CustomerRepository" .-> infra
```

## Sequência (criação)

```mermaid
sequenceDiagram
    Cliente->>CustomerController: POST /api/customers
    CustomerController->>CustomerAppService: create(command)
    CustomerAppService->>Document: of(raw) valida CPF/CNPJ
    CustomerAppService->>CustomerRepository: existsByDocument(document)
    CustomerAppService->>CustomerRepository: save(Customer.create(...))
    CustomerController-->>Cliente: 201 Created + Location
```

## Regras

- **Documento**: removida a máscara, aceita 11 dígitos (CPF, apenas dígitos + `.` e `-`) ou 14 caracteres (CNPJ numérico ou alfanumérico padrão RFB 2026: `[A-Z0-9]{12}[0-9]{2}` + `.`, `-`, `/`); rejeita caracteres repetidos e dígitos verificadores inválidos (`Document`). Inválido → `400`.
- **Unicidade global**: `UNIQUE(document)` considera clientes ativos e inativos → `409`.
- **Soft delete**: `DELETE` marca `active = false`; consultas, listagem, `PUT` e `DELETE` só enxergam ativos (inexistente/inativo → `404`).
- **Filtros**: `?document=` (com ou sem máscara; em branco = ausente) e `?name=` (contém, case-insensitive).

## Endpoints

| Método | Caminho | Sucesso | Erros |
|---|---|---|---|
| POST | `/api/customers` | 201 | 400, 409 |
| GET | `/api/customers` | 200 | 400 |
| GET | `/api/customers/{id}` | 200 | 400, 404 |
| PUT | `/api/customers/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/customers/{id}` | 204 | 404 |

Erros seguem `ProblemDetail` (RFC 9457), via `GlobalExceptionHandler`. Documentação: `/v3/api-docs` e `/swagger-ui.html`.
