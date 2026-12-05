package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Livro;

public class LivroMinDTO {
    private Long id;
    private String titulo;
    private Integer anoPublicacao;

    public LivroMinDTO() {
    }

    public LivroMinDTO(Long id, String titulo, Integer anoPublicacao) {
        this.id = id;
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
    }

    public LivroMinDTO(Livro entity) {
        id = entity.getId();
        titulo = entity.getTitulo();
        anoPublicacao = entity.getAnoPublicacao();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }
}
