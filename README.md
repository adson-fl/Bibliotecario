# Bibliotecario

Sistema de gerenciamento de biblioteca feito em **Java 17**, executado pelo terminal com um menu interativo.
Permite cadastrar livros e usuários, realizar empréstimos e devoluções, e calcula multa por atraso de acordo com o tipo de usuário.

> **Versão:** V1

---

## Funcionalidades

| Opção | Funcionalidade | Descrição |
|---|---|---|
| 1 | Cadastrar livro | Registra um livro com ISBN, título, autor e ano. |
| 2 | Listar livros | Mostra todos os livros e o status de cada um (`DISPONIVEL` ou `EMPRESTADO`). |
| 3 | Buscar livro | Procura livros por parte do título ou do autor, sem diferenciar maiúsculas e minúsculas. |
| 4 | Cadastrar usuário | Registra um **Aluno** (com matrícula) ou um **Professor** (com departamento). |
| 5 | Listar usuários | Mostra todos os usuários cadastrados. |
| 6 | Emprestar livro | Empresta um livro a um usuário, informando o ISBN e o ID. |
| 7 | Devolver livro | Registra a devolução pelo ISBN e informa a multa, se houver. |
| 8 | Listar empréstimos ativos | Mostra os empréstimos que ainda não foram devolvidos. |
| 0 | Sair | Encerra o sistema. |

Ao iniciar, o sistema já carrega alguns livros e usuários de exemplo, para facilitar os testes.

---

## Regras de negócio

### Tipos de usuário

| Tipo | Limite de livros ao mesmo tempo | Prazo de devolução | Multa por dia de atraso |
|---|---|---|---|
| Aluno | 3 | 7 dias | R$ 1,00 |
| Professor | 5 | 14 dias | R$ 0,50 |

### Empréstimo
O empréstimo só é feito se **todas** as condições abaixo forem atendidas. A verificação acontece antes de qualquer alteração, para que um erro não deixe o sistema pela metade.
1. O livro existe (busca pelo ISBN).
2. O usuário existe (busca pelo ID).
3. O livro está disponível.
4. O usuário não atingiu o seu limite de empréstimos ativos.

Quando as condições são atendidas, o livro passa a `EMPRESTADO`. A data de devolução prevista é calculada com o prazo do tipo de usuário, a partir da data do empréstimo.

### Devolução e multa
- O livro volta a ficar `DISPONIVEL` e a data de devolução é registrada.
- **Multa = dias de atraso × multa por dia do usuário.**
- Os dias de atraso são contados a partir da data prevista. Uma devolução no prazo ou antecipada não gera multa.

### Validações
- **Livro:** ISBN, título e autor são obrigatórios. O ano deve estar entre 1 e o ano atual.
- **Usuário:** ID, nome e e-mail são obrigatórios. O e-mail precisa conter `@`. O Aluno exige matrícula e o Professor exige departamento.
- **Sem duplicidade:** não é permitido cadastrar dois livros com o mesmo ISBN, nem dois usuários com o mesmo ID.
- **ISBN e ID padronizados:** espaços nas pontas são removidos e as letras viram maiúsculas. Por isso `" abc-1"` e `"ABC-1"` são o mesmo registro.
- **Entrada inválida no menu:** quando o usuário digita texto onde se espera um número, aparece uma mensagem de erro e o menu continua funcionando.

---

## Estrutura do projeto

```
src/br/com/mimhabibli/
├── Main.java                      # Menu interativo (entrada e saída pelo terminal)
├── model/                         # Entidades do domínio
│   ├── Identificavel.java         # Interface: todo registro tem um getId()
│   ├── Livro.java
│   ├── StatusLivro.java           # Enum: DISPONIVEL, EMPRESTADO
│   ├── Usuario.java               # Classe abstrata
│   ├── Aluno.java
│   ├── Professor.java
│   └── Emprestimo.java            # Datas, atraso e cálculo de multa
├── service/
│   └── Biblioteca.java            # Regras de negócio: cadastros, buscas, empréstimo e devolução
└── exception/                     # Exceções próprias do sistema
    ├── BibliotecaException.java
    ├── CadastroRepetidoException.java
    ├── LimiteEmprestimosException.java
    ├── LivroIndisponivelException.java
    └── RegistroNaoEncontradoException.java
```

O código está separado em camadas:
- O `Main` só conversa com o usuário: lê os dados e mostra os resultados.
- A `Biblioteca` concentra as regras de negócio.
- As classes de `model` guardam os dados e as regras de cada entidade.

---

## Diagrama de classes

```mermaid
classDiagram
    class Identificavel {
        <<interface>>
        +getId() String
    }
    class Usuario {
        <<abstract>>
        -id: String
        -nome: String
        -email: String
        +getLimiteLivros()* int
        +getPrazoDias()* int
        +getMultaPorDia()* double
    }
    class Aluno {
        -matricula: String
    }
    class Professor {
        -departamento: String
    }
    class Livro {
        -isbn: String
        -titulo: String
        -autor: String
        -ano: int
        -status: StatusLivro
        +emprestar()
        +devolver()
    }
    class StatusLivro {
        <<enumeration>>
        DISPONIVEL
        EMPRESTADO
    }
    class Emprestimo {
        -dtEmprestimo: LocalDate
        -dtPrevisto: LocalDate
        -dtDevolucao: LocalDate
        +estaAtivo() boolean
        +diasDeAtraso() long
        +calcularMulta() double
    }
    class Biblioteca {
        +cadastrarLivro(Livro)
        +cadastrarUsuario(Usuario)
        +buscarLivros(String) List
        +emprestar(String, String) Emprestimo
        +devolver(String) double
    }

    Identificavel <|.. Livro
    Identificavel <|.. Usuario
    Usuario <|-- Aluno
    Usuario <|-- Professor
    Livro --> StatusLivro
    Emprestimo --> Livro
    Emprestimo --> Usuario
    Biblioteca o-- Livro
    Biblioteca o-- Usuario
    Biblioteca o-- Emprestimo
```

### Hierarquia de exceções

```
RuntimeException
└── BibliotecaException
    ├── CadastroRepetidoException        # ISBN ou ID já cadastrado
    ├── RegistroNaoEncontradoException   # ISBN ou ID inexistente
    ├── LivroIndisponivelException       # livro já emprestado
    └── LimiteEmprestimosException       # usuário no limite de empréstimos
```

---

## Conceitos de Java aplicados

- **Encapsulamento:** atributos `private` (e `final` onde não mudam), acesso por getters e validação no construtor.
- **Herança e classe abstrata:** `Aluno` e `Professor` estendem `Usuario`.
- **Polimorfismo:** cada tipo de usuário define o próprio limite, prazo e multa. O `Emprestimo` e a `Biblioteca` usam essas regras sem precisar saber qual é o tipo.
- **Interface:** `Identificavel`.
- **Enum:** `StatusLivro`.
- **`equals` e `hashCode`:** o `Livro` é comparado pelo ISBN.
- **Exceções personalizadas** e tratamento com `try/catch` no menu, incluindo `InputMismatchException`.
- **Coleções:** `List` e `ArrayList`. As listagens devolvem uma cópia, para que a lista interna não seja alterada de fora.
- **Datas:** `LocalDate` e `ChronoUnit` para o cálculo dos dias de atraso.
- **Recursos modernos:** `switch` com `->` e text blocks (`"""`).

---

## Como executar

**Pré-requisito:** JDK 17 ou superior.

Na raiz do projeto, primeiro compile o código para a pasta `out` e depois execute.

**Windows (PowerShell):**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out br.com.mimhabibli.Main
```

**Linux / macOS / Git Bash:**
```bash
javac -d out $(find src -name "*.java")
java -cp out br.com.mimhabibli.Main
```

### Dados carregados ao iniciar

| Tipo | Identificador | Dados |
|---|---|---|
| Livro | `978-85-01` | Dom Casmurro, Machado de Assis (1899) |
| Livro | `978-85-02` | O Cortiço, Aluísio Azevedo (1890) |
| Livro | `978-85-03` | Vidas Secas, Graciliano Ramos (1938) |
| Aluno | `A1` | Ana Souza, matrícula 2024001 |
| Professor | `P1` | Carlos Lima, departamento Letras |

### Exemplo de uso

```
===== BIBLIOTECA =====
...
Escolha: 6
 ===== Emprestar livro =====
Codigo do Livro (Isbn): 978-85-01
Id do Usuario: A1
Emprestimo Realizado com Sucesso: [ [978-85-01] Dom Casmurro - Machado de Assis (1899) - EMPRESTADO ] [ Aluno:  [A1] - Ana Souza - ana@email.com [2024001] ] Emprestado em: 2026-12-20, Prazo de devolução: 2026-12-27, ...
```

---

## Limitações da V1

- Os dados ficam **apenas em memória**. Ao encerrar o programa, todos os cadastros e empréstimos são perdidos.
- A interface é somente pelo terminal.

---

## Autor

Desenvolvido por Adson Leite.
