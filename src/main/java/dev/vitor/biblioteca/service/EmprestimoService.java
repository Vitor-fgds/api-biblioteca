package dev.vitor.biblioteca.service;

import dev.vitor.biblioteca.dto.emprestimo.EmprestimoRequestDTO;
import dev.vitor.biblioteca.dto.emprestimo.EmprestimoResponseDTO;
import dev.vitor.biblioteca.exception.EntidadeNaoEncontradaException;
import dev.vitor.biblioteca.exception.RegraDeNegocioException;
import dev.vitor.biblioteca.model.Emprestimo;
import dev.vitor.biblioteca.model.Livro;
import dev.vitor.biblioteca.model.StatusEmprestimo;
import dev.vitor.biblioteca.model.Usuario;
import dev.vitor.biblioteca.repository.EmprestimoRepository;
import dev.vitor.biblioteca.repository.LivroRepository;
import dev.vitor.biblioteca.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private static final int DIAS_PARA_DEVOLUCAO = 14;

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository, LivroRepository livroRepository, UsuarioRepository usuarioRepository ){
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Emprestimo buscarEntidadePorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Empréstimo não encontrado"));
    }

    private EmprestimoResponseDTO toResponseDTO(Emprestimo emprestimo) {
        return new EmprestimoResponseDTO(
                emprestimo.getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getStatus()
        );
    }

    // Método para criar um novo empréstimo no banco de dados
    @Transactional
    public EmprestimoResponseDTO criar(EmprestimoRequestDTO dto) {

        // Verifica se o livro existe
        Livro livro = livroRepository.findById(dto.livroId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Livro não encontrado"));

        // Verifica se o usuario existe
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado"));

        // Verifica se existem livros disponíveis
        if (livro.getExemplaresDisponiveis() <= 0) {
            throw new RegraDeNegocioException("Não há exemplares disponíveis para este livro");
        }

        // Atualiza a quantidade de exemplares disponíveis
        livro.setExemplaresDisponiveis(livro.getExemplaresDisponiveis() - 1);
        // Salva o livro com a nova quantidade de exemplares disponíveis
        livroRepository.save(livro);


        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setUsuario(usuario);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(DIAS_PARA_DEVOLUCAO));
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        emprestimo = emprestimoRepository.save(emprestimo);
        return toResponseDTO(emprestimo);
    }

    @Transactional
    public EmprestimoResponseDTO devolver(Long id) {
        // Verifica se o empréstimo existe
        Emprestimo emprestimo = buscarEntidadePorId(id);

        // Verifica o estado do empréstimo
        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraDeNegocioException("Este empréstimo já foi devolvido");
        }

        // Atualiza as informações do empréstimo
        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

        // Atualiza os exemplares disponíveis do livro e salva suas novas informações
        Livro livro = emprestimo.getLivro();
        livro.setExemplaresDisponiveis(livro.getExemplaresDisponiveis() + 1);
        livroRepository.save(livro);

        // Salva as novas informações do empréstimo
        emprestimo = emprestimoRepository.save(emprestimo);
        return toResponseDTO(emprestimo);
    }

    public List<EmprestimoResponseDTO> listarTodos() {
        return emprestimoRepository.findAll()
                .stream()
                .map(emprestimo -> toResponseDTO(emprestimo))
                .toList();
    }

    public EmprestimoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public List<EmprestimoResponseDTO> listarPorUsuario(Long usuarioId) {

        // Verifica se o usuário passado existe
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntidadeNaoEncontradaException("Usuário não encontrado");
        }

        return emprestimoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(emprestimo -> toResponseDTO(emprestimo))
                .toList();
    }

    public List<EmprestimoResponseDTO> listarAtrasados() {
        return emprestimoRepository
                .findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo.ATIVO, LocalDate.now())
                .stream()
                .map(emprestimo -> toResponseDTO(emprestimo))
                .toList();
    }
}