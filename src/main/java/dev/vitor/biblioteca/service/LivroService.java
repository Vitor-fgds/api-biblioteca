package dev.vitor.biblioteca.service;

import dev.vitor.biblioteca.dto.livro.LivroRequestDTO;
import dev.vitor.biblioteca.dto.livro.LivroResponseDTO;
import dev.vitor.biblioteca.exception.EntidadeNaoEncontradaException;
import dev.vitor.biblioteca.exception.RegraDeNegocioException;
import dev.vitor.biblioteca.model.Autor;
import dev.vitor.biblioteca.model.Livro;
import dev.vitor.biblioteca.repository.AutorRepository;
import dev.vitor.biblioteca.repository.EmprestimoRepository;
import dev.vitor.biblioteca.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;
    private final EmprestimoRepository emprestimoRepository;

    @Autowired
    public LivroService(LivroRepository livroRepository, AutorRepository autorRepository, EmprestimoRepository emprestimoRepository){
        this.autorRepository = autorRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    // Método que retorna livro por id e lança exceção caso não exista, usado como verificação nos métodos abaixo
    private Livro buscarEntidadePorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Livro não encontrado"));
    }

    // Transforma uma entidade Livro em LivroResponseDTO para ser retornado na response
    private LivroResponseDTO toResponseDTO(Livro livro) {
        return new LivroResponseDTO(
                livro.getId(),
                livro.getTitulo(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getQuantidadeExemplares(),
                livro.getExemplaresDisponiveis(),
                livro.getAutor().getNome()
        );
    }

    // Criação de livro que verifica a existência de seu autor
    public LivroResponseDTO criar(LivroRequestDTO dto) {
        Autor autor = autorRepository.findById(dto.autorId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Autor não encontrado"));

        Livro livro = new Livro();
        livro.setTitulo(dto.titulo());
        livro.setIsbn(dto.isbn());
        livro.setAnoPublicacao(dto.anoPublicacao());
        livro.setQuantidadeExemplares(dto.quantidadeExemplares());
        // Na criação não existe nenhum exemplar emprestado ainda
        livro.setExemplaresDisponiveis(dto.quantidadeExemplares()); // ao criar, todos disponíveis
        // Passo o autor inteiro para o livro, na response apenas o seu nome é retornado
        livro.setAutor(autor);

        livro = livroRepository.save(livro);
        return toResponseDTO(livro);
    }

    // Método para retornar todos os livros do banco de dados
    public List<LivroResponseDTO> listarTodos() {
        return livroRepository.findAll()
                .stream()
                .map(livro -> toResponseDTO(livro))
                .toList();
    }

    // Método para buscar livro por id
    public LivroResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    // Método para listar livros de determinado autor, com verificação do autor
    public List<LivroResponseDTO> listarPorAutor(Long autorId) {
        if (!autorRepository.existsById(autorId)) {
            throw new EntidadeNaoEncontradaException("Autor não encontrado");
        }
        return livroRepository.findByAutorId(autorId)
                .stream()
                .map(livro -> toResponseDTO(livro))
                .toList();
    }

    public LivroResponseDTO atualizar(Long id, LivroRequestDTO dto) {
        Livro livro = buscarEntidadePorId(id);

        // Verificando se o autor enviado, possivelmente novo, realmente existe
        Autor autor = autorRepository.findById(dto.autorId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Autor não encontrado"));

        // Verificação da existência de exemplares suficientes para emprestar
        int exemplaresEmprestados = livro.getQuantidadeExemplares() - livro.getExemplaresDisponiveis();
        if (dto.quantidadeExemplares() < exemplaresEmprestados) {
            throw new RegraDeNegocioException(
                    "Não é possível reduzir a quantidade de exemplares abaixo do número já emprestado"
            );
        }

        livro.setTitulo(dto.titulo());
        livro.setIsbn(dto.isbn());
        livro.setAnoPublicacao(dto.anoPublicacao());
        livro.setExemplaresDisponiveis(dto.quantidadeExemplares() - exemplaresEmprestados);
        livro.setQuantidadeExemplares(dto.quantidadeExemplares());
        livro.setAutor(autor);

        livro = livroRepository.save(livro);
        return toResponseDTO(livro);
    }

    // Método de apagar livros, só funciona caso não exista empréstimos daquele livro
    public void deletar(Long id) {
        Livro livro = buscarEntidadePorId(id);

        boolean possuiEmprestimos = emprestimoRepository.findByLivroId(id).stream().count() > 0;
        if (possuiEmprestimos) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir um livro que possui histórico de empréstimos"
            );
        }

        livroRepository.delete(livro);
    }
}