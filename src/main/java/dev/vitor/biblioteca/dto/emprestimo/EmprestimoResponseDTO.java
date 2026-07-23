package dev.vitor.biblioteca.dto.emprestimo;


import dev.vitor.biblioteca.model.StatusEmprestimo;

import java.time.LocalDate;

public record EmprestimoResponseDTO(
        Long id,
        String tituloLivro,
        String nomeUsuario,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        StatusEmprestimo status
) {}