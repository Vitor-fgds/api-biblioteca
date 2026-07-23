package dev.vitor.biblioteca.dto.errors;

import java.time.LocalDateTime;

public record ErrorResponseDTO(
        LocalDateTime timestamp,
        Integer status,
        String erro,
        String mensagem,
        String caminho
){}
