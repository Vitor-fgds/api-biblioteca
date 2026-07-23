# Biblioteca API

API REST para gerenciamento de uma biblioteca, desenvolvida com Spring Boot. Permite cadastrar autores, livros e usuários, além de controlar o ciclo completo de empréstimos (criação, devolução e consulta de atrasos).

## Tecnologias

- Java 25
- Spring Boot 4.1.0
- Spring Data JPA
- Spring Web MVC
- Bean Validation
- PostgreSQL
- Lombok
- Maven

## Pré-requisitos

- JDK 25
- Docker e Docker Compose (para o banco de dados)

## Como executar

1. Suba o banco de dados PostgreSQL:

   ```bash
   docker compose up -d
   ```

2. Execute a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

A API ficará disponível em `http://localhost:8080`.

### Configuração

As credenciais e a URL do banco estão em `src/main/resources/application.properties`, já alinhadas com o `docker-compose.yaml`:

| Propriedade | Valor padrão |
|---|---|
| URL | `jdbc:postgresql://localhost:5454/biblioteca_db` |
| Usuário | `biblioteca_user` |
| Senha | `biblioteca_pass` |

O schema do banco é criado/atualizado automaticamente pelo Hibernate (`ddl-auto=update`).

## Estrutura do domínio

- **Autor**: nome e nacionalidade.
- **Livro**: título, ISBN, ano de publicação, quantidade total e disponível de exemplares; pertence a um autor.
- **Usuário**: nome, e-mail e CPF (únicos).
- **Empréstimo**: relaciona um livro a um usuário, com data do empréstimo, data prevista de devolução (14 dias), data real de devolução e status (`ATIVO`, `DEVOLVIDO`, `ATRASADO`).

## Endpoints

### Autores (`/autores`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/autores` | Cria um autor |
| GET | `/autores` | Lista todos os autores |
| GET | `/autores/{id}` | Busca autor por ID |
| PUT | `/autores/{id}` | Atualiza autor |
| DELETE | `/autores/{id}` | Remove autor (bloqueado se possuir livros) |

### Livros (`/livros`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/livros` | Cria um livro |
| GET | `/livros` | Lista todos os livros |
| GET | `/livros/{id}` | Busca livro por ID |
| GET | `/livros/autor/{autorId}` | Lista livros de um autor |
| PUT | `/livros/{id}` | Atualiza livro |
| DELETE | `/livros/{id}` | Remove livro (bloqueado se houver histórico de empréstimos) |

### Usuários (`/usuarios`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/usuarios` | Cria um usuário |
| GET | `/usuarios` | Lista todos os usuários |
| GET | `/usuarios/{id}` | Busca usuário por ID |
| PUT | `/usuarios/{id}` | Atualiza usuário |
| DELETE | `/usuarios/{id}` | Remove usuário (bloqueado se houver empréstimos ativos ou atrasados) |

### Empréstimos (`/emprestimos`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/emprestimos` | Cria um empréstimo (verifica disponibilidade de exemplares) |
| PATCH | `/emprestimos/{id}/devolver` | Registra a devolução de um empréstimo |
| GET | `/emprestimos` | Lista todos os empréstimos |
| GET | `/emprestimos/{id}` | Busca empréstimo por ID |
| GET | `/emprestimos/usuario/{usuarioId}` | Lista empréstimos de um usuário |
| GET | `/emprestimos/atrasados` | Lista empréstimos em atraso |

## Tratamento de erros

Erros de validação, regras de negócio e entidades não encontradas são tratados globalmente e retornados em um formato padronizado, com status HTTP apropriado (`400`, `404` ou `500`).

## Testes

```bash
./mvnw test
```
