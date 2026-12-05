package com.rafaelqueiroz.rqbiblioteca.dto;

import com.rafaelqueiroz.rqbiblioteca.entities.Livro;

import java.util.ArrayList;
import java.util.List;

public class LivroDTO {

    private Long id;

    private String titulo;
    private Integer anoPublicacao;

    private AutorDTO autor;

    private List<CategoriaDTO> categorias = new ArrayList<>();

    private List<EmprestimoDTO> emprestimos = new ArrayList<>();

    private List<AvaliacaoDTO> avaliacoes = new ArrayList<>();

    public LivroDTO() {
    }



    public LivroDTO(Livro entity) {
        id = entity.getId();
        titulo = entity.getTitulo();
        anoPublicacao = entity.getAnoPublicacao();



    }
}
