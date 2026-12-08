package com.rafaelqueiroz.rqbiblioteca.services;

import com.rafaelqueiroz.rqbiblioteca.dto.CategoriaDTO;
import com.rafaelqueiroz.rqbiblioteca.dto.CategoriaMinDTO;
import com.rafaelqueiroz.rqbiblioteca.entities.Categoria;
import com.rafaelqueiroz.rqbiblioteca.exceptions.ConflictException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.DatabaseException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.ResourceNotFoundException;
import com.rafaelqueiroz.rqbiblioteca.repositories.CategoriaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public CategoriaDTO findById(Long id) {
        Categoria entity = categoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        return new CategoriaDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<CategoriaMinDTO> findAll(Pageable pageable) {
        Page<Categoria> categorias = categoriaRepository.findAll(pageable);
        return categorias.map(CategoriaMinDTO::new);
    }

    @Transactional
    public CategoriaMinDTO insert(CategoriaMinDTO dto) {
        String nome = dto.getNome().trim();
        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new ConflictException("Já existe uma categoria com esse nome");
        }
        Categoria entity = new Categoria();
        entity.setNome(nome);
        categoriaRepository.save(entity);
        return new CategoriaMinDTO(entity);
    }

    @Transactional
    public CategoriaMinDTO update(Long id, CategoriaMinDTO dto) {
        Categoria entity = categoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));

        String nome = dto.getNome().trim();
        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflictException("Já existe uma categoria com esse nome");
        }

        entity.setNome(nome);
        return new CategoriaMinDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        categoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        try {
            categoriaRepository.deleteById(id);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha de integridade referencial");
        }
    }
}
