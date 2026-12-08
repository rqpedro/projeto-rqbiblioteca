package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Categoria;
import com.rafaelqueiroz.rqbiblioteca.entities.Livro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class CategoriaDTO {
    private Long id;
    @NotBlank(message = "Campo requerido")
    @Size(min = 2, max = 80, message = "Nome precisa ter de {min} a {max} caracteres")
    private String nome;
    private List<LivroMinDTO> livros = new ArrayList<>();

    public CategoriaDTO() {
    }

    public CategoriaDTO(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public CategoriaDTO(Categoria entity) {
        id = entity.getId();
        nome = entity.getNome();

        for (Livro livro : entity.getLivros()) {
            livros.add(new LivroMinDTO(livro));
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public List<LivroMinDTO> getLivros() {
        return livros;
    }
}
