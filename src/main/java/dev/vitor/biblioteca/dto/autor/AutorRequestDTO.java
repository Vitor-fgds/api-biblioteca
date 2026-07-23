package dev.vitor.biblioteca.dto.autor;

import jakarta.validation.constraints.NotBlank;

public record AutorRequestDTO(
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        String nacionalidade
) {}
