package dev.vitor.biblioteca.service;

import dev.vitor.biblioteca.dto.autor.AutorRequestDTO;
import dev.vitor.biblioteca.dto.autor.AutorResponseDTO;
import dev.vitor.biblioteca.exception.EntidadeNaoEncontradaException;
import dev.vitor.biblioteca.exception.RegraDeNegocioException;
import dev.vitor.biblioteca.model.Autor;
import dev.vitor.biblioteca.repository.AutorRepository;
import dev.vitor.biblioteca.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository autorRepository;
    private final LivroRepository livroRepository;

    @Autowired
    public AutorService(AutorRepository autorRepository, LivroRepository livroRepository) {
        this.autorRepository = autorRepository;
        this.livroRepository = livroRepository;
    }

    // Método para buscar autor por ID, lança exceções, utilizado como verificação nos métodos abaixo
    private Autor buscarEntidadePorId(Long id) {
        return this.autorRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Autor não encontrado"));
    }

    // Método para converter Autor para AutorResponseDTO
    private AutorResponseDTO toResponseDTO(Autor autor) {
        return new AutorResponseDTO(autor.getId(), autor.getNome(), autor.getNacionalidade());
    }


    public AutorResponseDTO criar(AutorRequestDTO dto) {
        Autor autor = new Autor();
        autor.setNome(dto.nome());
        autor.setNacionalidade(dto.nacionalidade());

        autor = this.autorRepository.save(autor);
        return toResponseDTO(autor);
    }

    // Método que retorna todos os autores e o converte para o response DTO
    public List<AutorResponseDTO> listarTodos() {
        return autorRepository.findAll()
                .stream()
                .map(autor -> toResponseDTO(autor))
                .toList();
    }

    // Verifica se o autor existe e converte para o DTO
    public AutorResponseDTO buscarPorId(Long id) {
        Autor autor = buscarEntidadePorId(id);
        return toResponseDTO(autor);
    }

    // Método que retorna o autor por ID e atualiza as suas informações
    public AutorResponseDTO atualizar(Long id, AutorRequestDTO dto) {
        Autor autor = buscarEntidadePorId(id);
        autor.setNome(dto.nome());
        autor.setNacionalidade(dto.nacionalidade());

        autor = autorRepository.save(autor);
        return toResponseDTO(autor);
    }

    // Método para deletar autor, verifica se ele não possui nenhum livro associado
    public void deletar(Long id) {
        Autor autor = buscarEntidadePorId(id);
        boolean possuiLivros = livroRepository.existsByAutorId(id);
        if (possuiLivros) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir um autor que possui livros cadastrados"
            );
        }

        autorRepository.delete(autor);
    }
}
