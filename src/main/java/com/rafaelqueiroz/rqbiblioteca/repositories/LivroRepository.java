package com.rafaelqueiroz.rqbiblioteca.repositories;

import com.rafaelqueiroz.rqbiblioteca.entities.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {
}
