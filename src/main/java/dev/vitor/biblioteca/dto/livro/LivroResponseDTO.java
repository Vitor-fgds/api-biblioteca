package dev.vitor.biblioteca.dto.livro;

public record LivroResponseDTO(
        Long id,
        String titulo,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeExemplares,
        Integer exemplaresDisponiveis,
        String nomeAutor
) {}