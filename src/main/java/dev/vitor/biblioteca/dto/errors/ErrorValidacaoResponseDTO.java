package dev.vitor.biblioteca.dto.errors;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorValidacaoResponseDTO(
        LocalDateTime timestamp,
        Integer status,
        String erro,
        List<CampoErro> mensagens,
        String caminho
) {
    public record CampoErro(String campo, String mensagem) {}
}
