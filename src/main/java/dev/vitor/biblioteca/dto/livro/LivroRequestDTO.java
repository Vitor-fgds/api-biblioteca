package dev.vitor.biblioteca.dto.livro;

import jakarta.validation.constraints.*;

public record LivroRequestDTO(
        @NotBlank(message = "Título é obrigatório")
        String titulo,

        @NotBlank(message = "ISBN é obrigatório")
        String isbn,

        @Positive(message = "Ano de publicação deve ser válido")
        Integer anoPublicacao,

        @NotNull(message = "Quantidade de exemplares é obrigatória")
        @Positive(message = "Quantidade de exemplares deve ser maior que zero")
        Integer quantidadeExemplares,

        @NotNull(message = "Autor é obrigatório")
        Long autorId
) {}
