package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoriaMinDTO {
    private Long id;
    @NotBlank(message = "Campo requerido")
    @Size(min = 2, max = 80, message = "Nome precisa ter de {min} a {max} caracteres")
    private String nome;

    public CategoriaMinDTO() {
    }

    public CategoriaMinDTO(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public CategoriaMinDTO(Categoria entity) {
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
