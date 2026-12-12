# Relação Documentação x Código

| Conceito DDD | Classe/Pacote no código |
|---|---|
| Bounded Context Cadastro | `com.grupo54.autorepairshopsystem` (`domain`, `application`, `infrastructure`, `web`) |
| Aggregate Root `Customer` | `domain/model/Customer.kt` |
| Value Object `Document` | `domain/model/Document.kt`, `DocumentType.kt` |
| Repositório (porta) | `domain/repository/CustomerRepository.kt` |
| Repositório (adaptador) | `infrastructure/persistence/repository/CustomerRepositoryImpl.kt` |
| Serviço de aplicação | `application/service/CustomerAppService.kt` |
| Exceções de domínio | `domain/exception/` |
