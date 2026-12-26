# Spec Delta

## Purpose

Fornece o gerenciamento do catálogo de serviços oferecidos pela oficina, com preço de referência para os orçamentos.

## ADDED Requirements

### Requirement: Cadastro de serviço
The system SHALL permitir cadastrar um serviço com nome e preço obrigatórios e descrição opcional.

#### Scenario: Cadastro bem-sucedido
- **WHEN** uma requisição `POST /api/services` é enviada com nome e preço válidos
- **THEN** o sistema cria o serviço ativo e retorna `201 Created` com header `Location`

#### Scenario: Rejeição de dados inválidos
- **WHEN** o nome está ausente, em branco ou tem mais de 100 caracteres, ou o preço está ausente, não é maior que zero ou tem mais de 2 casas decimais
- **THEN** o sistema retorna `400 Bad Request` em formato `ProblemDetail`

### Requirement: Unicidade global do nome
The system SHALL garantir que o nome do serviço seja único, sem diferenciar maiúsculas/minúsculas, incluindo serviços desativados.

#### Scenario: Nome já cadastrado
- **WHEN** uma requisição `POST` ou `PUT` informa o nome de outro serviço, ativo ou inativo
- **THEN** o sistema retorna `409 Conflict` em formato `ProblemDetail`

### Requirement: Consulta e listagem de serviços ativos
The system SHALL permitir consultar um serviço ativo por `UUID` e listar os serviços ativos, com filtro opcional por trecho do nome.

#### Scenario: Consulta de serviço ativo
- **WHEN** uma requisição `GET /api/services/{id}` é enviada para um serviço ativo
- **THEN** o sistema retorna `200 OK` com os dados do serviço

#### Scenario: Serviço inexistente ou desativado
- **WHEN** uma requisição `GET`, `PUT` ou `DELETE` em `/api/services/{id}` informa um serviço inexistente ou desativado
- **THEN** o sistema retorna `404 Not Found` em formato `ProblemDetail`

#### Scenario: Listagem com filtro por nome
- **WHEN** uma requisição `GET /api/services?name={trecho}` é enviada
- **THEN** o sistema retorna `200 OK` com os serviços ativos cujo nome contém o trecho, sem diferenciar maiúsculas/minúsculas

### Requirement: Atualização de serviço
The system SHALL permitir atualizar nome, descrição e preço de um serviço ativo, com as mesmas validações do cadastro.

#### Scenario: Atualização bem-sucedida
- **WHEN** uma requisição `PUT /api/services/{id}` é enviada com dados válidos para um serviço ativo
- **THEN** o sistema atualiza os dados e `updatedAt` e retorna `200 OK`

### Requirement: Exclusão lógica de serviço
The system SHALL desativar o serviço ao receber uma remoção, preservando o registro para o histórico de Ordens de Serviço.

#### Scenario: Remoção de serviço ativo
- **WHEN** uma requisição `DELETE /api/services/{id}` é enviada para um serviço ativo
- **THEN** o sistema marca o serviço como inativo e retorna `204 No Content`
