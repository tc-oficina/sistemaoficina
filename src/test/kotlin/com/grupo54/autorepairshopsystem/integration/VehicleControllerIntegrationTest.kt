package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.infrastructure.persistence.repository.CustomerJpaRepository
import com.grupo54.autorepairshopsystem.infrastructure.persistence.repository.VehicleJpaRepository
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Year
import java.util.UUID

@IntegrationTest
@AutoConfigureMockMvc
class VehicleControllerIntegrationTest {
    @Autowired
    lateinit var mvc: MockMvc

    @Autowired
    lateinit var vehicleJpaRepository: VehicleJpaRepository

    @Autowired
    lateinit var customerJpaRepository: CustomerJpaRepository

    private val idRegex = Regex("\"id\":\"([^\"]+)\"")

    @BeforeEach
    @AfterEach
    fun cleanUp() {
        vehicleJpaRepository.deleteAll()
        customerJpaRepository.deleteAll()
    }

    private fun createCustomer(name: String, doc: String): String {
        val result = mvc.perform(
            post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"$name","document":"$doc","email":"c@x.com","phone":"11999999999"}"""),
        )
            .andExpect(status().isCreated)
            .andReturn()
        return idOf(result)
    }

    private fun vehicleBody(
        customerId: String,
        plate: String,
        brand: String = "Toyota",
        model: String = "Corolla",
        year: Int = 2022,
    ) = """{"customerId":"$customerId","licensePlate":"$plate","brand":"$brand","model":"$model","year":$year}"""

    private fun createVehicle(
        customerId: String,
        plate: String,
        brand: String = "Toyota",
        model: String = "Corolla",
        year: Int = 2022,
    ): MvcResult =
        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, plate, brand, model, year)),
        )
            .andExpect(status().isCreated)
            .andReturn()

    private fun idOf(r: MvcResult) = idRegex.find(r.response.contentAsString)!!.groupValues[1]

    @Test
    fun `cria veiculo com placa antiga formatada e retorna 201 com Location sem expor dados sensiveis do cliente`() {
        val customerId = createCustomer("Maria", "529.982.247-25")

        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "abc-1234")),
        )
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.customerId").value(customerId))
            .andExpect(jsonPath("$.licensePlate").value("ABC1234"))
            .andExpect(jsonPath("$.brand").value("Toyota"))
            .andExpect(jsonPath("$.model").value("Corolla"))
            .andExpect(jsonPath("$.year").value(2022))
            .andExpect(jsonPath("$.active").value(true))
            .andExpect(jsonPath("$.document").doesNotExist())
            .andExpect(jsonPath("$.customer").doesNotExist())
            .andExpect(jsonPath("$.email").doesNotExist())
    }

    @Test
    fun `cria veiculo com placa Mercosul normalizada`() {
        val customerId = createCustomer("Maria", "52998224725")

        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "abc1d23", "Honda", "Civic", 2024)),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.licensePlate").value("ABC1D23"))
            .andExpect(jsonPath("$.brand").value("Honda"))
    }

    @Test
    fun `retorna 400 para placa invalida, campos ausentes ou ano fora da faixa`() {
        val customerId = createCustomer("Maria", "39053344705")

        for (payload in listOf(
            vehicleBody(customerId, "INVALIDA"),
            vehicleBody(customerId, "ABC@1234"),
            vehicleBody(customerId, "ABC12D3"),
            vehicleBody(customerId, "ABC1234", brand = "   "),
            vehicleBody(customerId, "ABC1234", model = "   "),
            vehicleBody(customerId, "ABC1234", year = 1899),
            vehicleBody(customerId, "ABC1234", year = Year.now().value + 2),
            "{}",
        )) {
            mvc.perform(post("/api/vehicles").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest)
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        }
    }

    @Test
    fun `retorna 404 ao cadastrar veiculo para cliente inexistente ou desativado`() {
        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(UUID.randomUUID().toString(), "ABC1234")),
        )
            .andExpect(status().isNotFound)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))

        val customerId = createCustomer("Maria", "39053344705")
        mvc.perform(delete("/api/customers/$customerId")).andExpect(status().isNoContent)

        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "ABC1234")),
        )
            .andExpect(status().isNotFound)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
    }

    @Test
    fun `retorna 409 para placa duplicada em veiculo ativo ou inativo`() {
        val customerId = createCustomer("Joao", "390.533.447-05")
        val vehicleId = idOf(createVehicle(customerId, "abc-1234"))

        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "ABC1234")),
        )
            .andExpect(status().isConflict)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.detail").value("Já existe um veículo cadastrado com a placa ABC1234"))

        mvc.perform(delete("/api/vehicles/$vehicleId")).andExpect(status().isNoContent)

        mvc.perform(
            post("/api/vehicles").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "abc-1234")),
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.detail").value("Já existe um veículo inativo cadastrado com a placa ABC1234"))
    }

    @Test
    fun `consulta por id e retorna 404 para inexistente ou 400 para id malformado`() {
        val customerId = createCustomer("Ana", "11144477735")
        val vehicleId = idOf(createVehicle(customerId, "ABC1D23"))

        mvc.perform(get("/api/vehicles/$vehicleId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.licensePlate").value("ABC1D23"))
            .andExpect(jsonPath("$.customerId").value(customerId))
            .andExpect(jsonPath("$.document").doesNotExist())

        mvc.perform(get("/api/vehicles/${UUID.randomUUID()}"))
            .andExpect(status().isNotFound)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))

        mvc.perform(get("/api/vehicles/invalido")).andExpect(status().isBadRequest)
    }

    @Test
    fun `lista com filtros por placa, cliente, marca e modelo ignorando inativos`() {
        val mariaId = createCustomer("Maria", "45317828791")
        val joaoId = createCustomer("Joao", "11222333000181")

        val corollaId = idOf(createVehicle(mariaId, "ABC-1234", "Toyota", "Corolla", 2022))
        createVehicle(joaoId, "ABC1D23", "Honda", "Civic", 2024)
        val removedId = idOf(createVehicle(mariaId, "XYZ-9876", "Toyota", "Hilux", 2023))
        mvc.perform(delete("/api/vehicles/$removedId")).andExpect(status().isNoContent)

        mvc.perform(get("/api/vehicles"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))

        mvc.perform(get("/api/vehicles").param("plate", "abc-1234"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(corollaId))

        mvc.perform(get("/api/vehicles").param("customerId", mariaId))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(corollaId))

        mvc.perform(get("/api/vehicles").param("brand", "toy").param("model", "coro"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(corollaId))

        mvc.perform(get("/api/vehicles").param("plate", ""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))

        mvc.perform(get("/api/vehicles").param("plate", "invalida"))
            .andExpect(status().isBadRequest)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))

        mvc.perform(get("/api/vehicles").param("customerId", "invalido"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `lista veiculos ativos de um cliente e retorna 404 para cliente inexistente ou inativo`() {
        val mariaId = createCustomer("Maria", "45317828791")
        val joaoId = createCustomer("Joao", "11222333000181")

        val v1 = idOf(createVehicle(mariaId, "ABC-1234"))
        val v2 = idOf(createVehicle(mariaId, "ABC1D23"))
        mvc.perform(delete("/api/vehicles/$v2")).andExpect(status().isNoContent)

        mvc.perform(get("/api/customers/$mariaId/vehicles"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(v1))

        mvc.perform(get("/api/customers/$joaoId/vehicles"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))

        mvc.perform(get("/api/customers/${UUID.randomUUID()}/vehicles"))
            .andExpect(status().isNotFound)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))

        mvc.perform(delete("/api/customers/$mariaId")).andExpect(status().isNoContent)
        mvc.perform(get("/api/customers/$mariaId/vehicles"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `atualiza veiculo com transferencia de proprietario e trata conflito e inexistente`() {
        val mariaId = createCustomer("Maria", "86288366757")
        val joaoId = createCustomer("Joao", "71428793860")

        val vehicleId = idOf(createVehicle(mariaId, "ABC-1234", "Toyota", "Corolla", 2022))
        createVehicle(joaoId, "XYZ9876", "Honda", "Civic", 2023)

        mvc.perform(
            put("/api/vehicles/$vehicleId").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(joaoId, "BRA2E19", "Toyota", "Corolla Altis", 2024)),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.customerId").value(joaoId))
            .andExpect(jsonPath("$.licensePlate").value("BRA2E19"))
            .andExpect(jsonPath("$.model").value("Corolla Altis"))
            .andExpect(jsonPath("$.year").value(2024))

        mvc.perform(
            put("/api/vehicles/$vehicleId").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(joaoId, "XYZ9876")),
        )
            .andExpect(status().isConflict)

        mvc.perform(
            put("/api/vehicles/${UUID.randomUUID()}").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(joaoId, "BRA2E19")),
        )
            .andExpect(status().isNotFound)

        mvc.perform(
            put("/api/vehicles/$vehicleId").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(UUID.randomUUID().toString(), "BRA2E19")),
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `soft delete independente retorna 204, preserva cliente ativo e depois retorna 404`() {
        val customerId = createCustomer("Rita", "93541134780")
        val vehicleId = idOf(createVehicle(customerId, "ABC1234"))

        mvc.perform(delete("/api/vehicles/$vehicleId")).andExpect(status().isNoContent)
        mvc.perform(get("/api/customers/$customerId")).andExpect(status().isOk)
        mvc.perform(delete("/api/vehicles/$vehicleId")).andExpect(status().isNotFound)
        mvc.perform(get("/api/vehicles/$vehicleId")).andExpect(status().isNotFound)
        mvc.perform(
            put("/api/vehicles/$vehicleId").contentType(MediaType.APPLICATION_JSON)
                .content(vehicleBody(customerId, "ABC1234")),
        ).andExpect(status().isNotFound)
        mvc.perform(delete("/api/vehicles/invalido")).andExpect(status().isBadRequest)
    }

    @Test
    fun `expoe documentacao OpenAPI dos endpoints de veiculos`() {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("\"/api/vehicles\"")))
            .andExpect(content().string(containsString("\"/api/vehicles/{id}\"")))
            .andExpect(content().string(containsString("\"/api/customers/{id}/vehicles\"")))
            .andExpect(content().string(containsString("application/problem+json")))
            .andExpect(content().string(containsString("ProblemDetail")))
    }
}
