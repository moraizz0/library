package com.cloudtech.library.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    // a) Página inicial
    @GetMapping("/")
    public Map<String, String> inicio() {
        return Map.of("mensagem", "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions");
    }

    // Status da aplicação
    @GetMapping("/status")
    public Map<String, String> status() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("status", "online");
        resposta.put("mensagem", "Aplicação da Biblioteca em execução");
        return resposta;
    }

    // f) Documentação dos endpoints
    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("endpoints", List.of(
                "/", "/status", "/livros", "/livros/cadastrar", "/livros/alterar/{id}", "/livros/{id}", "/documentacao"));
        resposta.put("detalhes", List.of(
                endpoint("GET", "/", "Mensagem de boas-vindas", "200"),
                endpoint("GET", "/status", "Verifica se a aplicação está online", "200"),
                endpoint("GET", "/livros", "Lista todos os livros", "200"),
                endpoint("POST", "/livros/cadastrar", "Cadastra um livro (JSON no corpo)", "201 / 400"),
                endpoint("PUT", "/livros/alterar/{id}", "Altera um livro (JSON no corpo)", "200 / 400 / 404"),
                endpoint("GET", "/livros/{id}", "Consulta um livro pelo id", "200 / 404"),
                endpoint("GET", "/documentacao", "Lista os endpoints", "200")));
        return resposta;
    }

    private static Map<String, String> endpoint(String metodo, String rota, String descricao, String respostas) {
        Map<String, String> e = new LinkedHashMap<>();
        e.put("metodo", metodo);
        e.put("rota", rota);
        e.put("descricao", descricao);
        e.put("respostas", respostas);
        return e;
    }
}