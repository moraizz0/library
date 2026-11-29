package com.cloudtech.library;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = "app.dados.pasta=target/test-data")
@AutoConfigureMockMvc
class LivroControllerTest {

    private static final String LIVRO_JSON = """
            {"titulo": "Banco de Dados para Iniciantes", "autor": "Maria Souza", "editora": "EduTech",
             "ano": 2023, "categoria": "Informática", "status": "Disponível"}
            """;

    @Autowired
    private MockMvc mockMvc;

    private long cadastrarLivro() throws Exception {
        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON).content(LIVRO_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");
        return id.longValue();
    }

    @Test
    @DisplayName("1. GET / retorna HTTP 200")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

    @Test
    @DisplayName("GET /status retorna aplicação online (HTTP 200)")
    void statusOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"));
    }

    @Test
    @DisplayName("2. GET /livros retorna lista e HTTP 200")
    void listagem() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("3. POST /livros/cadastrar retorna HTTP 201")
    void cadastro() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON).content(LIVRO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"));
    }

    @Test
    @DisplayName("3b. Cadastro com dados incompletos retorna HTTP 400")
    void cadastroInvalido() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"titulo\": \"Só o título\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("4. GET /livros/{id} retorna o livro solicitado")
    void consultaPorId() throws Exception {
        long id = cadastrarLivro();
        mockMvc.perform(get("/livros/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.autor").value("Maria Souza"));
    }

    @Test
    @DisplayName("5. PUT /livros/alterar/{id} atualiza o livro (200)")
    void atualizacao() throws Exception {
        long id = cadastrarLivro();
        mockMvc.perform(put("/livros/alterar/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Banco de Dados Essencial", "autor": "Maria Souza", "editora": "EduTech",
                                 "ano": 2024, "categoria": "Banco de Dados", "status": "Emprestado"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.status").value("Emprestado"));
    }

    @Test
    @DisplayName("6. GET /livros/{id} inexistente retorna HTTP 404")
    void livroInexistente() throws Exception {
        mockMvc.perform(get("/livros/999999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("6b. PUT em ID inexistente retorna HTTP 404")
    void alterarInexistente() throws Exception {
        mockMvc.perform(put("/livros/alterar/999999")
                        .contentType(MediaType.APPLICATION_JSON).content(LIVRO_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("7. GET /documentacao retorna os endpoints")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints", hasSize(7)))
                .andExpect(jsonPath("$.endpoints", hasItem("/status")))
                .andExpect(jsonPath("$.endpoints", hasItem("/livros/cadastrar")));
    }
}