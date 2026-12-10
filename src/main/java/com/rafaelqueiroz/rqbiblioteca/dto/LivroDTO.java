package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Categoria;
import com.rafaelqueiroz.rqbiblioteca.entities.Livro;
import java.util.ArrayList;
import java.util.List;

public class LivroDTO {

    private Long id;
    private String titulo;
    private Integer anoPublicacao;

    private AutorMinDTO autor;

    private List<CategoriaMinDTO> categorias = new ArrayList<>();


    public LivroDTO() {
    }

    public LivroDTO(Long id, String titulo, Integer anoPublicacao, AutorMinDTO autor) {
        this.id = id;
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
        this.autor = autor;
    }

    public LivroDTO(Livro entity) {
        id = entity.getId();
        titulo = entity.getTitulo();
        anoPublicacao = entity.getAnoPublicacao();

        autor = new AutorMinDTO(entity.getAutor());

        for (Categoria categoria : entity.getCategorias()) {
            categorias.add(new CategoriaMinDTO(categoria));
        }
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

    public AutorMinDTO getAutor() {
        return autor;
    }

    public List<CategoriaMinDTO> getCategorias() {
        return categorias;
    }
}
