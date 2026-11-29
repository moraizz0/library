# library — Biblioteca CloudTech Solutions

API REST (Java 25 + Spring Boot 4) para gerenciar o acervo de livros: consulta, cadastro, consulta por ID e alteração.

**URL pública:** library-production-2c5f119c.up.railway.app 

## Executar
```bash
./mvnw spring-boot:run   # API em http://localhost:8080
./mvnw test              # testes JUnit 5 + MockMvc
```

## Endpoints
| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| GET | / | Mensagem de boas-vindas | 200 |
| GET | /livros | Lista os livros | 200 |
| POST | /livros/cadastrar | Cadastra um livro | 201 / 400 |
| PUT | /livros/alterar/{id} | Altera um livro | 200 / 400 / 404 |
| GET | /livros/{id} | Consulta livro por ID | 200 / 404 |
| GET | /documentacao | Lista os endpoints | 200 |

Atributos: id, titulo, autor, editora, ano, categoria, status (Disponível ou Emprestado).

## Fluxo DevOps
feature/* → PR para develop → PR para main → GitHub Actions (build, testes, .jar) → Railway (deploy automático da main)