# Linguagem Ubíqua

## Contexto Cadastro

| Termo | Significado | Código |
|---|---|---|
| Cliente | Pessoa física ou jurídica atendida pela oficina | `Customer` |
| Documento | CPF (11 dígitos) ou CNPJ (14 dígitos), armazenado sem máscara | `Document` |
| Veículo | Automóvel vinculado a um cliente ativo, identificado por placa única | `Vehicle` |
| Placa | Identificador brasileiro padrão antigo (`LLLNNNN`) ou Mercosul (`LLLNLNN`), armazenado em maiúsculas sem hífen | `LicensePlate` |
| Serviço | Serviço oferecido pela oficina (ex.: troca de óleo), com preço de referência | `ServiceItem` |
| Catálogo de serviços | Conjunto dos serviços ativos oferecidos pela oficina | `GET /api/services` |
| Desativar | Exclusão lógica do cliente, veículo ou serviço, preservando histórico | `Customer.deactivate()`, `Vehicle.deactivate()`, `ServiceItem.deactivate()` |
