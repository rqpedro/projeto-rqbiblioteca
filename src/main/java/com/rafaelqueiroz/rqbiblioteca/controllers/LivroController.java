package com.rafaelqueiroz.rqbiblioteca.controllers;

import com.rafaelqueiroz.rqbiblioteca.dto.LivroDTO;
import com.rafaelqueiroz.rqbiblioteca.dto.LivroMinDTO;
import com.rafaelqueiroz.rqbiblioteca.dto.LivroRequestDTO;
import com.rafaelqueiroz.rqbiblioteca.services.LivroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(value = "/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }


    @GetMapping(value = "/{id}")
    public ResponseEntity<LivroDTO> findById(@PathVariable Long id){
        LivroDTO dto = livroService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<Page<LivroMinDTO>> findAll(Pageable pageable){
        Page<LivroMinDTO> dto = livroService.findAll(pageable);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<LivroDTO> insert(@Valid @RequestBody LivroRequestDTO dto) {
        LivroDTO novoLivro = livroService.insert(dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(novoLivro.getId()).toUri();
        return ResponseEntity.created(uri).body(novoLivro);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<LivroDTO> update(@PathVariable Long id, @Valid @RequestBody LivroRequestDTO dto) {
        LivroDTO livroAtualizado = livroService.update(id, dto);
        return ResponseEntity.ok(livroAtualizado);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        livroService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
