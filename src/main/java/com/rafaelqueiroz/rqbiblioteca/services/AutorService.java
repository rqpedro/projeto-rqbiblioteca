package com.rafaelqueiroz.rqbiblioteca.services;

import com.rafaelqueiroz.rqbiblioteca.dto.AutorDTO;
import com.rafaelqueiroz.rqbiblioteca.entities.Autor;
import com.rafaelqueiroz.rqbiblioteca.exceptions.BusinessException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.DatabaseException;
import com.rafaelqueiroz.rqbiblioteca.exceptions.ResourceNotFoundException;
import com.rafaelqueiroz.rqbiblioteca.repositories.AutorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutorService {

    public static final String NOME_RESERVADO = "Anônimo";

    private final AutorRepository autorRepository;
    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @Transactional(readOnly = true)
    public AutorDTO findById(Long id) {
        Autor entity = autorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        return new AutorDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<AutorDTO> findAll(Pageable pageable) {
        Page<Autor> result = autorRepository.findAll(pageable);
        return result.map(AutorDTO::new);
    }

    @Transactional
    public AutorDTO insert(AutorDTO dto) {

        if (isNomeReservado(dto.getNome())) {
            throw new BusinessException("O nome 'Anônimo' é reservado e não pode ser usado");
        }

        Autor entity = new Autor();
        copyDtoToEntity(dto, entity);
        autorRepository.save(entity);
        return new AutorDTO(entity);
    }

    @Transactional
    public AutorDTO update(Long id, AutorDTO dto) {
        Autor entity = autorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado"));
        if (isNomeReservado(entity.getNome())) {
            throw new BusinessException("O autor 'Anônimo' é reservado e não pode ser alterado");
        }
        if (isNomeReservado(dto.getNome())) {
            throw new BusinessException("O nome 'Anônimo' é reservado e não pode ser usado");
        }
        copyDtoToEntity(dto, entity);
        return new AutorDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        Autor entity = autorRepository.findById(id).orElseThrow( () -> new ResourceNotFoundException("Recurso não encontrado"));
        if (isNomeReservado(entity.getNome())) {
            throw new BusinessException("O autor 'Anônimo' é reservado e não pode ser apagado");
        }
        try {
            autorRepository.deleteById(id);
            autorRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha de integridade referencial");
        }
    }

    // Métodos auxiliares
    private void copyDtoToEntity(AutorDTO dto, Autor entity) {
        entity.setNome(dto.getNome().trim());

        String nacionalidade = dto.getNacionalidade();
        entity.setNacionalidade(nacionalidade == null || nacionalidade.isBlank() ? null : nacionalidade.trim());
    }

    private boolean isNomeReservado(String nome) {
        return NOME_RESERVADO.equalsIgnoreCase(nome.trim());
    }


}
