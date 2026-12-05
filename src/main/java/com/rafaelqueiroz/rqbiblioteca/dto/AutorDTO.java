package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Autor;
import com.rafaelqueiroz.rqbiblioteca.entities.Livro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class AutorDTO {

    private Long id;
    @NotBlank(message = "Campo requerido")
    @Size(min = 2, max = 80, message = "Nome precisa ter de {min} a {max} caracteres")
    private String nome;
    @Size(max = 80, message = "Nacionalidade deve ter no máximo {max} caracteres")
    private String nacionalidade;
    private List<LivroMinDTO> livros = new ArrayList<>();

    public AutorDTO() {
    }

    public AutorDTO(Long id, String nome, String nacionalidade) {
        this.id = id;
        this.nome = nome;
        this.nacionalidade = nacionalidade;
    }

    public AutorDTO(Autor entity) {
        id = entity.getId();
        nome = entity.getNome();
        nacionalidade = entity.getNacionalidade();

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

    public String getNacionalidade() {
        return nacionalidade;
    }

    public List<LivroMinDTO> getLivros() {
        return livros;
    }
}
