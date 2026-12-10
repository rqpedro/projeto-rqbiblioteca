package com.rafaelqueiroz.rqbiblioteca.services;

import com.rafaelqueiroz.rqbiblioteca.dto.LivroDTO;
import com.rafaelqueiroz.rqbiblioteca.dto.LivroMinDTO;
import com.rafaelqueiroz.rqbiblioteca.dto.LivroRequestDTO;
import com.rafaelqueiroz.rqbiblioteca.entities.Autor;
import com.rafaelqueiroz.rqbiblioteca.entities.Categoria;
import com.rafaelqueiroz.rqbiblioteca.entities.Livro;
import com.rafaelqueiroz.rqbiblioteca.exceptions.BusinessException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.DatabaseException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.ResourceNotFoundException;
import com.rafaelqueiroz.rqbiblioteca.repositories.AutorRepository;
import com.rafaelqueiroz.rqbiblioteca.repositories.CategoriaRepository;
import com.rafaelqueiroz.rqbiblioteca.repositories.LivroRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;

    public LivroService(LivroRepository livroRepository, AutorRepository autorRepository, CategoriaRepository categoriaRepository) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public LivroDTO findById(Long id) {
        Livro entity = livroRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        return new LivroDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<LivroMinDTO> findAll(Pageable pageable) {
        Page<Livro> livros = livroRepository.findAll(pageable);
        return livros.map(LivroMinDTO::new);
    }

    @Transactional
    public LivroDTO insert(LivroRequestDTO dto) {
        Livro livro = new Livro();
        copyRequestToEntity(dto, livro);
        livroRepository.save(livro);
        return new LivroDTO(livro);
    }

    @Transactional
    public LivroDTO update(Long id, LivroRequestDTO dto) {
        Livro livro = livroRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        copyRequestToEntity(dto, livro);
        return new LivroDTO(livro);
    }
    
    @Transactional
    public void delete(Long id) {
        livroRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        try {
            livroRepository.deleteById(id);
            livroRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha de integridade referencial");
        }
    }

    // Métodos auxiliares
    private void copyRequestToEntity(LivroRequestDTO dto, Livro livro) {
        livro.setTitulo(dto.getTitulo().trim());

        int anoAtual = Year.now().getValue();
        if (dto.getAnoPublicacao() != null && dto.getAnoPublicacao() > anoAtual) {
            throw new BusinessException("O ano informado precisa ser menor ou igual ao ano atual");
        }
        livro.setAnoPublicacao(dto.getAnoPublicacao());

        Autor autor;
        if (dto.getAutorId() == null) {
            autor = autorRepository.findByNome(AutorService.NOME_RESERVADO)
                    .orElseThrow(() -> new IllegalStateException("Autor padrão não encontrado"));
        } else {
            autor = autorRepository.findById(dto.getAutorId())
                    .orElseThrow(() -> new BusinessException("Autor informado não existe"));
        }
        livro.setAutor(autor);

        livro.getCategorias().clear();
        if (dto.getCategoriaIds() != null && !dto.getCategoriaIds().isEmpty()) {
            List<Categoria> categorias = categoriaRepository.findAllById(dto.getCategoriaIds());
            if (categorias.size() != dto.getCategoriaIds().size()) {
                throw new BusinessException("Uma ou mais categorias informadas não existem");
            }
            livro.getCategorias().addAll(categorias);
        }
    }

}
