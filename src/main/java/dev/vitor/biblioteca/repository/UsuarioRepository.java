package dev.vitor.biblioteca.repository;

import dev.vitor.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Query para retornar usuário a partir de seu email
    Optional<Usuario> findByEmail(String email);

    // Query para verificar se existe um usuário com determinado email (evitar duplicidades)
    boolean existsByEmail(String email);

    //  Query para verificar se existe um usuário com determinado CPF (evitar duplicidades)
    boolean existsByCpf(String cpf);
}