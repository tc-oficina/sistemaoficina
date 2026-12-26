package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.infrastructure.persistence.repository.CustomerJpaRepository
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
import java.util.UUID

@IntegrationTest
@AutoConfigureMockMvc
class CustomerControllerIntegrationTest {
    @Autowired
    lateinit var mvc: MockMvc

    @Autowired
    lateinit var customerJpaRepository: CustomerJpaRepository

    private val idRegex = Regex("\"id\":\"([^\"]+)\"")

    private val contact = ""","email":"c@x.com","phone":"11999999999""""

    @BeforeEach
    fun setUp() {
        customerJpaRepository.deleteAll()
    }

    private fun body(name: String, doc: String, extra: String = contact) =
        """{"name":"$name","document":"$doc"$extra}"""

    private fun create(name: String, doc: String): MvcResult =
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body(name, doc)))
            .andReturn()

    private fun idOf(r: MvcResult) = idRegex.find(r.response.contentAsString)!!.groupValues[1]

    @Test
    fun `cria cliente com CPF formatado e retorna 201 com Location`() {
        mvc.perform(
            post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                .content(body("Maria", "529.982.247-25")),
        )
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.document").value("52998224725"))
            .andExpect(jsonPath("$.documentType").value("CPF"))
            .andExpect(jsonPath("$.active").value(true))
    }

    @Test
    fun `cria cliente CNPJ`() {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body("Empresa", "11.222.333/0001-81")))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.documentType").value("CNPJ"))
            .andExpect(jsonPath("$.email").value("c@x.com"))
    }

    @Test
    fun `retorna 400 para documento invalido, nome em branco e email invalido`() {
        for (payload in listOf(
            body("Maria", "11111111111"),
            body("Maria", "12345678900"),
            body(" ", "39053344705"),
            body("Maria", "39053344705", ",\"email\":\"invalido\",\"phone\":\"1199\""),
            body("Maria", "39053344705", ",\"phone\":\"1199\""),
            body("Maria", "39053344705", ",\"email\":\"m@x.com\""),
            body("Maria", "39053344705", ",\"email\":\"m@x.com\",\"phone\":\" \""),
            "{}",
        )) {
            mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest)
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        }
    }

    @Test
    fun `retorna 409 para documento duplicado ativo e inativo`() {
        val id = idOf(create("Joao", "390.533.447-05"))
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body("Outro", "39053344705")))
            .andExpect(status().isConflict)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.detail").value("Já existe um cliente cadastrado com o documento 39053344705"))
        mvc.perform(delete("/api/customers/$id")).andExpect(status().isNoContent)
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body("Outro", "39053344705")))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.detail").value("Já existe um cliente inativo cadastrado com o documento 39053344705"))
    }

    @Test
    fun `consulta por id e retorna 404 para inexistente ou id malformado`() {
        val id = idOf(create("Ana", "11144477735"))
        mvc.perform(get("/api/customers/$id")).andExpect(status().isOk).andExpect(jsonPath("$.name").value("Ana"))
        mvc.perform(get("/api/customers/${UUID.randomUUID()}"))
            .andExpect(status().isNotFound)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        mvc.perform(get("/api/customers/abc")).andExpect(status().isBadRequest)
    }

    @Test
    fun `lista com filtros por documento e nome ignorando inativos`() {
        val id = idOf(create("Zeca Filtravel", "45317828791"))
        create("Outro Cliente", "11222333000181")
        mvc.perform(get("/api/customers"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
        mvc.perform(get("/api/customers").param("document", "453.178.287-91"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(id))
        mvc.perform(get("/api/customers").param("name", "zeca filtra"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
        mvc.perform(get("/api/customers").param("document", ""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
        mvc.perform(get("/api/customers").param("document", "invalido"))
            .andExpect(status().isBadRequest)
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        mvc.perform(delete("/api/customers/$id")).andExpect(status().isNoContent)
        mvc.perform(get("/api/customers").param("name", "zeca filtra"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `atualiza cliente e trata conflito e inexistente`() {
        val id = idOf(create("Carlos", "86288366757"))
        create("Outro", "71428793860")
        mvc.perform(
            put("/api/customers/$id").contentType(MediaType.APPLICATION_JSON)
                .content(body("Carlos Souza", "862.883.667-57", ",\"email\":\"c@x.com\",\"phone\":\"1133334444\"")),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Carlos Souza"))
            .andExpect(jsonPath("$.phone").value("1133334444"))
        mvc.perform(put("/api/customers/$id").contentType(MediaType.APPLICATION_JSON).content(body("Carlos", "71428793860")))
            .andExpect(status().isConflict)
        mvc.perform(put("/api/customers/${UUID.randomUUID()}").contentType(MediaType.APPLICATION_JSON).content(body("X", "86288366757")))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `soft delete retorna 204 e depois 404`() {
        val id = idOf(create("Rita", "93541134780"))
        mvc.perform(delete("/api/customers/$id")).andExpect(status().isNoContent)
        mvc.perform(delete("/api/customers/$id")).andExpect(status().isNotFound)
        mvc.perform(get("/api/customers/$id")).andExpect(status().isNotFound)
        mvc.perform(put("/api/customers/$id").contentType(MediaType.APPLICATION_JSON).content(body("Rita", "93541134780")))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `expoe documentacao OpenAPI dos endpoints de clientes`() {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk)
            .andExpect(content().string(org.hamcrest.Matchers.containsString("\"/api/customers\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/customers/{id}")))
    }
}
