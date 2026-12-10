package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Autor;

public class AutorMinDTO {
    private Long id;
    private String nome;

    public AutorMinDTO() {
    }

    public AutorMinDTO(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public AutorMinDTO(Autor entity) {
        id = entity.getId();
        nome = entity.getNome();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
