package com.cloudtech.library.repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.cloudtech.library.models.Livro;

import tools.jackson.core.type.TypeReference;

@Repository
public class LivroRepository {

    private final ArquivoJson<Livro> arquivo;
    private final List<Livro> livros;
    private final AtomicLong sequencia;

    public LivroRepository(@Value("${app.dados.pasta:data}") String pasta) {
        this.arquivo = new ArquivoJson<>(Path.of(pasta, "livros.json"), new TypeReference<List<Livro>>() {});
        this.livros = arquivo.ler();
        long maiorId = livros.stream().mapToLong(Livro::getId).max().orElse(0);
        this.sequencia = new AtomicLong(maiorId);

        // Acervo inicial com os exemplos do enunciado
        if (livros.isEmpty()) {
            salvar(new Livro(null, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"));
            salvar(new Livro(null, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
        }
    }

    public synchronized List<Livro> listar() {
        return List.copyOf(livros);
    }

    public synchronized Optional<Livro> buscarPorId(Long id) {
        return livros.stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    public synchronized Livro salvar(Livro livro) {
        livro.setId(sequencia.incrementAndGet());
        livros.add(livro);
        arquivo.gravar(livros);
        return livro;
    }

    public synchronized Optional<Livro> atualizar(Long id, Livro dados) {
        Optional<Livro> existente = buscarPorId(id);
        existente.ifPresent(l -> {
            l.setTitulo(dados.getTitulo());
            l.setAutor(dados.getAutor());
            l.setEditora(dados.getEditora());
            l.setAno(dados.getAno());
            l.setCategoria(dados.getCategoria());
            l.setStatus(dados.getStatus());
            arquivo.gravar(livros);
        });
        return existente;
    }
}