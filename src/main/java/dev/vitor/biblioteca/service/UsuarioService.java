package dev.vitor.biblioteca.service;

import dev.vitor.biblioteca.dto.usuario.UsuarioRequestDTO;
import dev.vitor.biblioteca.dto.usuario.UsuarioResponseDTO;
import dev.vitor.biblioteca.exception.EntidadeNaoEncontradaException;
import dev.vitor.biblioteca.exception.RegraDeNegocioException;
import dev.vitor.biblioteca.model.StatusEmprestimo;
import dev.vitor.biblioteca.model.Usuario;
import dev.vitor.biblioteca.repository.AutorRepository;
import dev.vitor.biblioteca.repository.EmprestimoRepository;
import dev.vitor.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;


    public UsuarioService(UsuarioRepository usuarioRepository, EmprestimoRepository emprestimoRepository){
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    private Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado"));
    }

    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        return new UsuarioResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getCpf());
    }

    // Criação de novo usuário
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        // Verifica se o email do novo usuário já existe
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new RegraDeNegocioException("Já existe um usuário cadastrado com este email");
        }

        // Verifica se o cpf do novo usuário já existe
        if (usuarioRepository.existsByCpf(dto.cpf())) {
            throw new RegraDeNegocioException("Já existe um usuário cadastrado com este CPF");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setCpf(dto.cpf());

        usuario = usuarioRepository.save(usuario);
        return toResponseDTO(usuario);
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(usuario -> toResponseDTO(usuario))
                .toList();
    }

    public UsuarioResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    // Método para atualizar usuário, verifica se o novo email e cpf já foram cadastrados
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = buscarEntidadePorId(id);

        // Se o email não for o mesmo e existir um usuário com o novo email, lança exceção
        if (!usuario.getEmail().equals(dto.email()) && usuarioRepository.existsByEmail(dto.email())) {
            throw new RegraDeNegocioException("Já existe um usuário cadastrado com este email");
        }

        // Se o cpf não for o mesmo e existir um usuário com o novo cpf, lança exceção
        if (!usuario.getCpf().equals(dto.cpf()) && usuarioRepository.existsByCpf(dto.cpf())) {
            throw new RegraDeNegocioException("Já existe um usuário cadastrado com este CPF");
        }

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setCpf(dto.cpf());

        usuario = usuarioRepository.save(usuario);
        return toResponseDTO(usuario);
    }

    public void deletar(Long id) {
        Usuario usuario = this.buscarEntidadePorId(id);

        // Verifica se o usuário possui empréstimos ativos existentes antes de deletar
        if(this.emprestimoRepository.existsByUsuarioIdAndStatusIn(id, StatusEmprestimo.ATIVO)){
            throw new RegraDeNegocioException("Este usuário ainda tem empréstimos ativos!");
        }

        // Verifica se o usuário possui empréstimos atrasados existentes antes de deletar
        if(this.emprestimoRepository.existsByUsuarioIdAndStatusIn(id, StatusEmprestimo.ATRASADO)){
            throw new RegraDeNegocioException("Este usuário ainda tem empréstimos atrasados!");
        }

        usuarioRepository.delete(usuario);
    }
}
