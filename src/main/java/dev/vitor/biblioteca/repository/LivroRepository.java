package dev.vitor.biblioteca.repository;

import dev.vitor.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    // Query que realiza o select dos livros escritos pelo autor de determinado ID
    List<Livro> findByAutorId(Long autorId);

    // Query para verificar se existem livros escritos pelo autor x, utilizada para evitar a exclusão de autores
    boolean existsByAutorId(Long autorId);

    // Query para retornar os livros a partir dos títulos
    List<Livro> findByTituloContainingIgnoreCase(String titulo);
}