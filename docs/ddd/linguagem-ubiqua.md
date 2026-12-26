# Linguagem Ubíqua

## Contexto Cadastro

| Termo | Significado | Código |
|---|---|---|
| Cliente | Pessoa física ou jurídica atendida pela oficina | `Customer` |
| Documento | CPF (11 dígitos) ou CNPJ (14 dígitos), armazenado sem máscara | `Document` |
| Veículo | Automóvel vinculado a um cliente ativo, identificado por placa única | `Vehicle` |
| Placa | Identificador brasileiro padrão antigo (`LLLNNNN`) ou Mercosul (`LLLNLNN`), armazenado em maiúsculas sem hífen | `LicensePlate` |
| Desativar | Exclusão lógica do cliente ou veículo, preservando histórico | `Customer.deactivate()`, `Vehicle.deactivate()` |
