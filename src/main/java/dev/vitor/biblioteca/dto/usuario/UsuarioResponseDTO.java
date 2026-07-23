package dev.vitor.biblioteca.dto.usuario;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String cpf
) {}
