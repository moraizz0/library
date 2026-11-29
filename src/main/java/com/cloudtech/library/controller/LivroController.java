package com.cloudtech.library.controller;

import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cloudtech.library.models.Livro;
import com.cloudtech.library.repository.LivroRepository;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    // b) Consultar livros
    @GetMapping
    public List<Livro> listar() {
        return repository.listar();
    }

    // Ajuda ao abrir /livros/cadastrar no navegador (o cadastro em si é via POST)
    @GetMapping("/cadastrar")
    public Map<String, Object> instrucoesCadastro() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("mensagem", "Para cadastrar um livro, envie um POST para /livros/cadastrar com o JSON abaixo");
        resposta.put("exemplo", new Livro(null, "Banco de Dados para Iniciantes", "Maria Souza",
                "EduTech", 2023, "Informática", "Disponível"));
        return resposta;
    }

    // e) Consultar livro por ID (404 se não existir)
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return repository.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado(id));
    }

    // c) Cadastrar novo livro (201 Created)
    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Livro livro) {
        String erro = validar(livro);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.salvar(livro));
    }

    // d) Alterar informações de um livro (200 OK)
    @PutMapping("/alterar/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Livro dados) {
        String erro = validar(dados);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        return repository.atualizar(id, dados)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado(id));
    }

    private String validar(Livro l) {
        if (vazio(l.getTitulo()) || vazio(l.getAutor()) || vazio(l.getEditora())
                || l.getAno() == null || vazio(l.getCategoria()) || vazio(l.getStatus())) {
            return "Os campos titulo, autor, editora, ano, categoria e status são obrigatórios";
        }
        if (l.getAno() < 0 || l.getAno() > Year.now().getValue()) {
            return "Ano de publicação inválido";
        }
        if (!l.getStatus().equalsIgnoreCase("Disponível") && !l.getStatus().equalsIgnoreCase("Emprestado")) {
            return "status deve ser 'Disponível' ou 'Emprestado'";
        }
        return null;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Livro com id " + id + " não encontrado"));
    }
}
