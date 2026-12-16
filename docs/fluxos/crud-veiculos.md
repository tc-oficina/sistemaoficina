# Fluxo: CRUD de Veículos

Bounded Context **Cadastro**. Implementação seguindo a Onion Architecture ([estrutura-onion.md](../arquitetura/estrutura-onion.md)), com `Vehicle` modelado como Aggregate Root independente de `Customer` (referência exclusiva por `customerId: UUID`).

## Arquitetura

```mermaid
flowchart LR
    web["web: VehicleController / GlobalExceptionHandler"] --> app["application: VehicleAppService"]
    app --> dom["domain: Vehicle, LicensePlate, VehicleRepository, CustomerRepository"]
    infra["infrastructure: VehicleRepositoryImpl / CustomerRepositoryImpl (JPA)"] --> dom
    app -. "portas VehicleRepository e CustomerRepository" .-> infra
```

## Sequência (criação)

```mermaid
sequenceDiagram
    Cliente->>VehicleController: POST /api/vehicles
    VehicleController->>VehicleAppService: create(command)
    VehicleAppService->>LicensePlate: of(raw) normaliza e valida placa
    VehicleAppService->>CustomerRepository: findActiveById(customerId)
    VehicleAppService->>VehicleRepository: findByLicensePlate(plate)
    VehicleAppService->>VehicleRepository: save(Vehicle.create(...))
    VehicleController-->>Cliente: 201 Created + Location
```

## Regras

- **Placa (`LicensePlate`)**: normalizada com `trim`, conversão para maiúsculas e remoção de hífen (`-`). Aceita exclusivamente caracteres `[A-Za-z0-9-]` e valida localmente o padrão brasileiro antigo (`^[A-Z]{3}[0-9]{4}$`, ex.: `ABC1234`) ou Mercosul (`^[A-Z]{3}[0-9][A-Z][0-9]{2}$`, ex.: `ABC1D23`). Placa inválida → `400`.
  - *Nota de escopo (MVP):* validação externa em APIs de órgãos de trânsito (Senatran/DETRAN) ou birôs pagos está fora do escopo do MVP.
- **Faixa de ano e campos obrigatórios**: `brand` e `model` obrigatórios (máx. 100 caracteres); `year` entre `1900` e `ano atual + 1`. Inválido → `400`.
- **Vínculo com cliente ativo**: `POST /api/vehicles`, `PUT /api/vehicles/{id}` (que permite transferência de proprietário para outro cliente ativo) e `GET /api/customers/{id}/vehicles` exigem que o `customerId` exista e esteja ativo (`CustomerNotFoundException` → `404`).
- **Unicidade global**: `UNIQUE(license_plate)` (`uk_vehicles_license_plate`) considera veículos ativos e inativos → `409`.
- **Soft delete independente**: `DELETE /api/vehicles/{id}` marca `active = false` sem alterar o estado do cliente proprietário, preservando o histórico de Ordens de Serviço. Consultas, listagem, `PUT` e `DELETE` só enxergam veículos ativos (inexistente/inativo → `404`).
- **Privacidade (minimização de dados)**: `VehicleResponse` retorna apenas `customerId` como referência ao proprietário, nunca expondo dados pessoais sensíveis do cliente (como CPF/CNPJ, e-mail ou telefone).
- **Filtros**: `?plate=` (antiga ou Mercosul, com ou sem hífen; em branco = ausente; malformada → `400`), `?customerId=` (UUID), `?brand=` e `?model=` (contém, case-insensitive).

## Endpoints

| Método | Caminho | Sucesso | Erros |
|---|---|---|---|
| POST | `/api/vehicles` | 201 | 400, 404, 409 |
| GET | `/api/vehicles` | 200 | 400 |
| GET | `/api/vehicles/{id}` | 200 | 400, 404 |
| GET | `/api/customers/{id}/vehicles` | 200 | 400, 404 |
| PUT | `/api/vehicles/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/vehicles/{id}` | 204 | 400, 404 |

Erros seguem `ProblemDetail` (RFC 9457), via `GlobalExceptionHandler`. Documentação: `/v3/api-docs` e `/swagger-ui.html`.
