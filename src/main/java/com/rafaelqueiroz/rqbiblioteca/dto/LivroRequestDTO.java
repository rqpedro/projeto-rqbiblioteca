package com.rafaelqueiroz.rqbiblioteca.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

public class LivroRequestDTO {
    @NotBlank(message = "Campo requerido")
    @Size(min = 2, max = 80, message = "Título precisa ter de {min} a {max} caracteres")
    private String titulo;
    @Min(value = 1800, message = "Ano de publicação não pode ser menor do que {value}")
    private Integer anoPublicacao;
    private Long autorId;
    private Set<Long> categoriaIds = new HashSet<>();

    public LivroRequestDTO() {
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public Long getAutorId() {
        return autorId;
    }

    public Set<Long> getCategoriaIds() {
        return categoriaIds;
    }
}
