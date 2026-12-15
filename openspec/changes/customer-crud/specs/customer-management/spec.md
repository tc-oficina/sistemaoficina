# Spec Delta

## Purpose

Fornece o gerenciamento completo do cadastro de clientes da oficina mecânica (criação, consulta, listagem com filtros, atualização e exclusão lógica), garantindo validação e unicidade de CPF/CNPJ e preservação do histórico.

## ADDED Requirements

### Requirement: Cadastro de cliente com CPF ou CNPJ válido
The system SHALL permitir o cadastro de um novo cliente informando nome, documento (CPF ou CNPJ), e-mail e telefone obrigatórios, armazenando o documento normalizado sem máscara (CPF apenas dígitos; CNPJ numérico ou alfanumérico em maiúsculas no padrão RFB 2026) e classificando automaticamente seu tipo (`CPF` ou `CNPJ`).

#### Scenario: Cadastro bem-sucedido com CPF formatado
- **WHEN** um cliente envia uma requisição `POST /api/customers` com nome válido, CPF válido com máscara (`123.456.789-09`), e-mail e telefone válidos
- **THEN** o sistema cria o cliente ativo, retorna status `201 Created` com header `Location`, documento normalizado sem máscara, tipo `CPF` e identificadores/timestamps gerados

#### Scenario: Cadastro bem-sucedido com CNPJ
- **WHEN** um cliente envia uma requisição `POST /api/customers` com razão social válida, CNPJ válido, e-mail e telefone válidos
- **THEN** o sistema cria o cliente ativo, retorna status `201 Created` com documento normalizado sem máscara e tipo `CNPJ`

#### Scenario: Rejeição de CPF ou CNPJ com dígitos verificadores inválidos
- **WHEN** um cliente envia uma requisição `POST /api/customers` com CPF ou CNPJ de formato incorreto, sequência repetida (ex.: `11111111111`) ou dígito verificador inválido
- **THEN** o sistema rejeita a requisição com status `400 Bad Request` em formato `ProblemDetail`

#### Scenario: Rejeição de campos obrigatórios ausentes ou e-mail inválido
- **WHEN** um cliente envia uma requisição `POST /api/customers` sem nome, e-mail ou telefone, com algum deles em branco ou com e-mail em formato inválido
- **THEN** o sistema rejeita a requisição com status `400 Bad Request` em formato `ProblemDetail`

### Requirement: Unicidade global de documento (CPF/CNPJ)
The system SHALL garantir unicidade global do documento normalizado entre todos os clientes cadastrados, incluindo registros previamente desativados, impedindo duplicidade de histórico para a mesma pessoa ou empresa.

#### Scenario: Tentativa de cadastrar documento já existente em cliente ativo
- **WHEN** um cliente envia uma requisição `POST /api/customers` com um CPF ou CNPJ já cadastrado em outro cliente ativo (com ou sem máscara)
- **THEN** o sistema rejeita a requisição com status `409 Conflict` em formato `ProblemDetail`

#### Scenario: Tentativa de cadastrar documento pertencente a cliente desativado
- **WHEN** um cliente envia uma requisição `POST /api/customers` com um CPF ou CNPJ pertencente a um cliente previamente removido via soft delete
- **THEN** o sistema rejeita a requisição com status `409 Conflict` em formato `ProblemDetail`

### Requirement: Consulta de cliente por identificador
The system SHALL permitir consultar os dados detalhados de um cliente ativo pelo seu identificador único (`UUID`).

#### Scenario: Consulta de cliente ativo existente
- **WHEN** uma requisição `GET /api/customers/{id}` é enviada para um cliente ativo existente
- **THEN** o sistema retorna status `200 OK` com os dados completos do cliente

#### Scenario: Consulta de cliente inexistente ou desativado
- **WHEN** uma requisição `GET /api/customers/{id}` é enviada para um `UUID` inexistente ou pertencente a um cliente desativado
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Listagem e busca de clientes ativos
The system SHALL permitir listar clientes ativos e filtrar opcionalmente por documento (CPF/CNPJ, aceitando entrada com ou sem máscara) ou por trecho do nome (busca insensível a maiúsculas/minúsculas).

#### Scenario: Listagem de todos os clientes ativos sem filtros
- **WHEN** uma requisição `GET /api/customers` é enviada sem parâmetros de filtro
- **THEN** o sistema retorna status `200 OK` contendo apenas clientes ativos (excluindo clientes removidos via soft delete)

#### Scenario: Busca de cliente por CPF/CNPJ
- **WHEN** uma requisição `GET /api/customers?document={cpfOuCnpj}` é enviada com um documento válido (com ou sem máscara)
- **THEN** o sistema normaliza o filtro e retorna status `200 OK` com o cliente ativo correspondente, ou lista vazia caso não exista

#### Scenario: Busca de clientes por trecho do nome
- **WHEN** uma requisição `GET /api/customers?name={trecho}` é enviada
- **THEN** o sistema retorna status `200 OK` com os clientes ativos cujo nome contém o trecho informado (case-insensitive)

### Requirement: Atualização de dados do cliente
The system SHALL permitir atualizar nome, documento (CPF/CNPJ), e-mail e telefone de um cliente ativo existente, aplicando as mesmas regras de validação de documento e unicidade global.

#### Scenario: Atualização bem-sucedida de cliente ativo
- **WHEN** uma requisição `PUT /api/customers/{id}` é enviada com dados válidos para um cliente ativo
- **THEN** o sistema atualiza os dados e o timestamp de atualização, retornando status `200 OK` com o cliente atualizado

#### Scenario: Atualização com documento duplicado de outro cliente
- **WHEN** uma requisição `PUT /api/customers/{id}` informa um CPF/CNPJ que já pertence a outro cliente (ativo ou inativo)
- **THEN** o sistema rejeita a atualização com status `409 Conflict` em formato `ProblemDetail`

#### Scenario: Atualização de cliente inexistente ou desativado
- **WHEN** uma requisição `PUT /api/customers/{id}` é enviada para um identificador inexistente ou de um cliente já desativado
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Exclusão lógica (soft delete) de cliente
The system SHALL realizar exclusão lógica de clientes ao receber uma requisição de remoção, marcando o registro como inativo para preservar o histórico de veículos e Ordens de Serviço.

#### Scenario: Remoção lógica de cliente ativo
- **WHEN** uma requisição `DELETE /api/customers/{id}` é enviada para um cliente ativo
- **THEN** o sistema marca o cliente como inativo, preserva o registro na base de dados e retorna status `204 No Content`

#### Scenario: Remoção de cliente inexistente ou já desativado
- **WHEN** uma requisição `DELETE /api/customers/{id}` é enviada para um `UUID` inexistente ou de cliente já inativo
- **THEN** o sistema retorna status `404 Not Found` em formato `ProblemDetail`

### Requirement: Documentação OpenAPI/Swagger dos endpoints de clientes
The system SHALL expor a especificação OpenAPI e a interface Swagger UI documentando todos os endpoints, parâmetros, schemas de requisição/resposta e códigos de erro do recurso de clientes.

#### Scenario: Consulta à documentação OpenAPI
- **WHEN** um consumidor acessa `/v3/api-docs` ou `/swagger-ui.html`
- **THEN** o sistema exibe a documentação completa das operações de `/api/customers` com descrições, exemplos e respostas de sucesso e erro (`200`, `201`, `204`, `400`, `404`, `409`)
