package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.infrastructure.persistence.repository.ServiceItemJpaRepository
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID
import kotlin.test.assertFalse

@IntegrationTest
@AutoConfigureMockMvc
class ServiceItemControllerIntegrationTest {
    @Autowired
    lateinit var mvc: MockMvc

    @Autowired
    lateinit var serviceItemJpaRepository: ServiceItemJpaRepository

    private val idRegex = Regex("\"id\":\"([^\"]+)\"")

    @BeforeEach
    @AfterEach
    fun cleanUp() {
        serviceItemJpaRepository.deleteAll()
    }

    private fun body(name: String, price: String = "150.00") =
        """{"name":"$name","description":"Descrição","price":$price}"""

    private fun postService(payload: String): ResultActions =
        mvc.perform(post("/api/services").contentType(MediaType.APPLICATION_JSON).content(payload))

    private fun putService(id: String, payload: String): ResultActions =
        mvc.perform(put("/api/services/$id").contentType(MediaType.APPLICATION_JSON).content(payload))

    private fun create(name: String): String {
        val result = postService(body(name)).andExpect(status().isCreated).andReturn()
        return idRegex.find(result.response.contentAsString)!!.groupValues[1]
    }

    private fun ResultActions.andExpectProblem(expected: Int) {
        andExpect(status().`is`(expected))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
    }

    @Test
    fun `cria servico e retorna 201 com Location`() {
        postService(body("  Troca de óleo  ", "150.5"))
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.name").value("Troca de óleo"))
            .andExpect(jsonPath("$.description").value("Descrição"))
            .andExpect(jsonPath("$.price").value(150.5))
            .andExpect(jsonPath("$.active").value(true))
    }

    @Test
    fun `cria servico sem descricao`() {
        postService("""{"name":"Alinhamento","price":80}""")
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.price").value(80.0))
    }

    @Test
    fun `retorna 400 para dados invalidos ou ausentes`() {
        for (payload in listOf(
            "{}",
            """{"name":"Alinhamento"}""",
            body("   "),
            body("a".repeat(101)),
            body("Alinhamento", "0"),
            body("Alinhamento", "-10"),
            body("Alinhamento", "10.999"),
            body("Alinhamento", "100000000"),
            body("Alinhamento", "\"abc\""),
        )) {
            postService(payload).andExpectProblem(400)
        }
    }

    @Test
    fun `retorna 409 para nome duplicado em servico ativo ou inativo`() {
        val id = create("Troca de óleo")
        postService(body("TROCA DE ÓLEO")).andExpectProblem(409)

        mvc.perform(delete("/api/services/$id")).andExpect(status().isNoContent)
        postService(body("Troca de óleo")).andExpectProblem(409)
    }

    @Test
    fun `consulta por id e retorna 404 para inexistente ou 400 para id malformado`() {
        val id = create("Troca de óleo")
        mvc.perform(get("/api/services/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id))

        mvc.perform(get("/api/services/${UUID.randomUUID()}")).andExpectProblem(404)
        mvc.perform(get("/api/services/invalido")).andExpectProblem(400)
    }

    @Test
    fun `lista ativos com filtro por nome`() {
        val oilId = create("Troca de óleo")
        create("Alinhamento")
        val removedId = create("Troca de pneu")
        mvc.perform(delete("/api/services/$removedId")).andExpect(status().isNoContent)

        mvc.perform(get("/api/services"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("Alinhamento"))
        mvc.perform(get("/api/services").param("name", "TROCA"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(oilId))
    }

    @Test
    fun `atualiza servico e trata conflito, dados invalidos e inexistente`() {
        val id = create("Troca de óleo")
        create("Alinhamento")

        putService(id, body("Troca de óleo sintético", "220"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Troca de óleo sintético"))
            .andExpect(jsonPath("$.price").value(220.0))
        putService(id, body("alinhamento")).andExpectProblem(409)
        putService(id, body("Troca de óleo", "0")).andExpectProblem(400)
        putService(UUID.randomUUID().toString(), body("Balanceamento")).andExpectProblem(404)
    }

    @Test
    fun `soft delete retorna 204, preserva registro e depois retorna 404`() {
        val id = create("Troca de óleo")
        mvc.perform(delete("/api/services/$id")).andExpect(status().isNoContent)

        assertFalse(serviceItemJpaRepository.findById(UUID.fromString(id)).get().active)
        mvc.perform(get("/api/services/$id")).andExpectProblem(404)
        mvc.perform(delete("/api/services/$id")).andExpectProblem(404)
        putService(id, body("Troca de óleo")).andExpectProblem(404)
    }

    @Test
    fun `expoe documentacao OpenAPI dos endpoints de servicos`() {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("\"/api/services\"")))
            .andExpect(content().string(containsString("\"/api/services/{id}\"")))
    }
}
