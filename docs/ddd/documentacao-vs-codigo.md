# Relação Documentação x Código

| Conceito DDD | Classe/Pacote no código |
|---|---|
| Bounded Context Cadastro | `com.grupo54.autorepairshopsystem` (`domain`, `application`, `infrastructure`, `web`) |
| Aggregate Root `Customer` | `domain/model/Customer.kt` |
| Aggregate Root `Vehicle` | `domain/model/Vehicle.kt` |
| Aggregate Root `ServiceItem` | `domain/model/ServiceItem.kt` |
| Value Object `Document` | `domain/model/Document.kt`, `DocumentType.kt` |
| Value Object `LicensePlate` | `domain/model/LicensePlate.kt` |
| Repositório (portas) | `domain/repository/CustomerRepository.kt`, `VehicleRepository.kt`, `ServiceItemRepository.kt` |
| Repositório (adaptadores) | `infrastructure/persistence/repository/CustomerRepositoryImpl.kt`, `VehicleRepositoryImpl.kt`, `ServiceItemRepositoryImpl.kt` |
| Serviços de aplicação | `application/service/CustomerAppService.kt`, `VehicleAppService.kt`, `ServiceItemAppService.kt` |
| Exceções de domínio | `domain/exception/` |
