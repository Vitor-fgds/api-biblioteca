package dev.vitor.biblioteca.repository;

import dev.vitor.biblioteca.model.Emprestimo;
import dev.vitor.biblioteca.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // Query para listar emprestimos de determinado usuário
    List<Emprestimo> findByUsuarioId(Long usuarioId);

    // Query para encontrar emprestimos de determinado usuário que estejam em determinado status
    List<Emprestimo> findByUsuarioIdAndStatus(Long usuarioId, StatusEmprestimo status);

    // Query para retornar os emprestimos de determinado livro
    List<Emprestimo> findByLivroId(Long livroId);

    // Query para retornar os emprestimos por status e depois da data de devolução
    List<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo status, LocalDate data);

    // Query para verificar se existem emprestimos de determinado usuário em determinado estado
    boolean existsByUsuarioIdAndStatusIn(Long usuarioId, StatusEmprestimo status);
}