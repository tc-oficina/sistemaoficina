# Spec Delta

## Purpose

Fornece o gerenciamento completo do cadastro de veículos da oficina mecânica (criação vinculada a cliente ativo, consulta, listagem com filtros, listagem por cliente, atualização com transferência de proprietário e exclusão lógica), garantindo validação sintática local e unicidade global da placa brasileira sem expor dados sensíveis do cliente.

## ADDED Requirements

### Requirement: Cadastro de veículo com placa brasileira válida e cliente ativo
The system SHALL permitir o cadastro de um novo veículo informando `customerId` (de um cliente ativo), placa, marca, modelo e ano obrigatórios, validando localmente o formato de placa brasileira nos padrões antigo (`LLLNNNN`) e Mercosul (`LLLNLNN`), armazenando a placa normalizada em maiúsculas sem hífen e validando o ano no intervalo de `1900` até o ano corrente + 1. Validação externa em APIs de órgãos de trânsito (Senatran/DETRAN) fica fora do escopo do MVP.

#### Scenario: Cadastro bem-sucedido com placa no padrão antigo formatada
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` com `customerId` de um cliente ativo, placa válida no padrão antigo com hífen (`abc-1234`), marca, modelo e ano válidos
- **THEN** o sistema cria o veículo ativo, retorna status `201 Created` com header `Location`, placa normalizada (`ABC1234`), `customerId` e timestamps gerados, sem incluir CPF/CNPJ do cliente na resposta

#### Scenario: Cadastro bem-sucedido com placa no padrão Mercosul
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` com `customerId` de um cliente ativo, placa válida no padrão Mercosul (`abc1d23`), marca, modelo e ano válidos
- **THEN** o sistema cria o veículo ativo e retorna status `201 Created` com a placa normalizada (`ABC1D23`)

#### Scenario: Rejeição de placa em formato inválido
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` com placa fora dos padrões brasileiro antigo e Mercosul ou contendo caracteres não permitidos
- **THEN** o sistema rejeita a requisição com status `400 Bad Request` em formato `ProblemDetail`

#### Scenario: Rejeição de campos obrigatórios ausentes ou ano fora da faixa
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` sem `customerId`, placa, marca, modelo ou ano, com textos em branco ou com ano menor que `1900` ou maior que o ano corrente + 1
- **THEN** o sistema rejeita a requisição com status `400 Bad Request` em formato `ProblemDetail`

#### Scenario: Rejeição de cadastro para cliente inexistente ou desativado
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` informando um `customerId` inexistente ou pertencente a um cliente previamente desativado
- **THEN** o sistema rejeita a requisição com status `404 Not Found` em formato `ProblemDetail`

### Requirement: Unicidade global de placa de veículo
The system SHALL garantir unicidade global da placa normalizada entre todos os veículos cadastrados, incluindo registros previamente desativados, impedindo duplicidade de histórico para o mesmo veículo.

#### Scenario: Tentativa de cadastrar placa já existente em veículo ativo
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` com uma placa já cadastrada em outro veículo ativo (com ou sem hífen, independentemente de maiúsculas/minúsculas)
- **THEN** o sistema rejeita a requisição com status `409 Conflict` em formato `ProblemDetail`

#### Scenario: Tentativa de cadastrar placa pertencente a veículo desativado
- **WHEN** um consumidor envia uma requisição `POST /api/vehicles` com uma placa pertencente a um veículo previamente removido via soft delete
- **THEN** o sistema rejeita a requisição com status `409 Conflict` em formato `ProblemDetail`

### Requirement: Consulta de veículo por identificador
The system SHALL permitir consultar os dados detalhados de um veículo ativo pelo seu identificador único (`UUID`), retornando apenas o `customerId` como referência ao proprietário sem expor dados pessoais sensíveis (como CPF/CNPJ).

#### Scenario: Consulta de veículo ativo existente
- **WHEN** uma requisição `GET /api/vehicles/{id}` é enviada para um veículo ativo existente
- **THEN** o sistema retorna status `200 OK` com `id`, `customerId`, `licensePlate`, `brand`, `model`, `year`, `active`, `createdAt` e `updatedAt`

#### Scenario: Consulta de veículo inexistente ou desativado
- **WHEN** uma requisição `GET /api/vehicles/{id}` é enviada para um `UUID` inexistente ou pertencente a um veículo desativado
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Listagem e busca de veículos ativos
The system SHALL permitir listar veículos ativos e filtrar opcionalmente por placa (aceitando entrada com ou sem hífen), por `customerId`, por trecho de marca (case-insensitive) ou por trecho de modelo (case-insensitive).

#### Scenario: Listagem de todos os veículos ativos sem filtros
- **WHEN** uma requisição `GET /api/vehicles` é enviada sem parâmetros de filtro
- **THEN** o sistema retorna status `200 OK` contendo apenas veículos ativos (excluindo veículos removidos via soft delete)

#### Scenario: Busca de veículo por placa
- **WHEN** uma requisição `GET /api/vehicles?plate={placa}` é enviada com uma placa válida (com ou sem hífen)
- **THEN** o sistema normaliza o filtro e retorna status `200 OK` com o veículo ativo correspondente, ou lista vazia caso não exista

#### Scenario: Busca de veículos por cliente, marca ou modelo
- **WHEN** uma requisição `GET /api/vehicles` é enviada com `?customerId={uuid}`, `?brand={trecho}` ou `?model={trecho}` (combinados ou isolados)
- **THEN** o sistema retorna status `200 OK` com os veículos ativos que satisfazem todos os filtros informados

### Requirement: Listagem de veículos ativos de um cliente
The system SHALL expor um sub-recurso de leitura para listar todos os veículos ativos vinculados a um cliente ativo específico.

#### Scenario: Listagem de veículos de um cliente ativo
- **WHEN** uma requisição `GET /api/customers/{id}/vehicles` é enviada para um cliente ativo existente
- **THEN** o sistema retorna status `200 OK` com a lista de veículos ativos vinculados a esse cliente (ou lista vazia se ele não possuir veículos ativos)

#### Scenario: Listagem de veículos de cliente inexistente ou desativado
- **WHEN** uma requisição `GET /api/customers/{id}/vehicles` é enviada para um `UUID` inexistente ou de cliente desativado
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Atualização de dados do veículo e transferência de proprietário
The system SHALL permitir atualizar `customerId`, placa, marca, modelo e ano de um veículo ativo existente, aplicando as mesmas regras de validação de placa, faixa de ano, unicidade global de placa e existência de cliente ativo para o proprietário informado.

#### Scenario: Atualização bem-sucedida de veículo ativo incluindo transferência de proprietário
- **WHEN** uma requisição `PUT /api/vehicles/{id}` é enviada com dados válidos e `customerId` de outro cliente ativo
- **THEN** o sistema atualiza os dados do veículo, vincula ao novo `customerId` e atualiza o timestamp `updatedAt`, retornando status `200 OK`

#### Scenario: Atualização com placa duplicada de outro veículo
- **WHEN** uma requisição `PUT /api/vehicles/{id}` informa uma placa que já pertence a outro veículo (ativo ou inativo)
- **THEN** o sistema rejeita a atualização com status `409 Conflict` em formato `ProblemDetail`

#### Scenario: Atualização de veículo inexistente, desativado ou para cliente inexistente/desativado
- **WHEN** uma requisição `PUT /api/vehicles/{id}` é enviada para um veículo inexistente/desativado ou informa um `customerId` inexistente/desativado
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Exclusão lógica (soft delete) independente de veículo
The system SHALL realizar exclusão lógica de veículos ao receber uma requisição de remoção, marcando o registro como inativo para preservar o histórico de Ordens de Serviço sem afetar o estado do cliente proprietário.

#### Scenario: Remoção lógica de veículo ativo
- **WHEN** uma requisição `DELETE /api/vehicles/{id}` é enviada para um veículo ativo
- **THEN** o sistema marca o veículo como inativo, preserva o registro na base de dados e retorna status `204 No Content`

#### Scenario: Remoção de veículo inexistente ou já desativado
- **WHEN** uma requisição `DELETE /api/vehicles/{id}` é enviada para um `UUID` inexistente ou de veículo já inativo
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Documentação OpenAPI/Swagger dos endpoints de veículos
The system SHALL expor a especificação OpenAPI e a interface Swagger UI documentando todos os endpoints, parâmetros, schemas de requisição/resposta e códigos de erro dos recursos de veículos (`/api/vehicles` e `/api/customers/{id}/vehicles`).

#### Scenario: Consulta à documentação OpenAPI
- **WHEN** um consumidor acessa `/v3/api-docs` ou `/swagger-ui.html`
- **THEN** o sistema exibe a documentação completa das operações de `/api/vehicles` e `GET /api/customers/{id}/vehicles` com descrições, exemplos e respostas de sucesso e erro (`200`, `201`, `204`, `400`, `404`, `409`)
