package dev.vitor.biblioteca.dto.emprestimo;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequestDTO(
        @NotNull(message = "Livro é obrigatório")
        Long livroId,

        @NotNull(message = "Usuário é obrigatório")
        Long usuarioId
) {}
