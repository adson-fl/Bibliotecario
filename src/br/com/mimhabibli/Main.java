package br.com.mimhabibli;

import br.com.mimhabibli.exception.BibliotecaException;
import br.com.mimhabibli.model.Aluno;
import br.com.mimhabibli.model.Emprestimo;
import br.com.mimhabibli.model.Livro;
import br.com.mimhabibli.model.Professor;
import br.com.mimhabibli.model.Usuario;
import br.com.mimhabibli.service.Biblioteca;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    private static Scanner sc = new Scanner(System.in); // Entrada
    private static Biblioteca biblioteca = new Biblioteca();

    private static void exibirMenu() {
        System.out.println("""
                ===== BIBLIOTECA =====
                1 - Cadastrar livro
                2 - Listar livros
                3 - Buscar livro
                4 - Cadastrar usuário
                5 - Listar usuários
                6 - Emprestar livro
                7 - Devolver livro
                8 - Listar empréstimos ativos
                0 - Sair
                """);
    }

    private static void carregarDadosIniciais() {
        biblioteca.cadastrarLivro(new Livro("978-85-01", "Dom Casmurro", "Machado de Assis", 1899));
        biblioteca.cadastrarLivro(new Livro("978-85-02", "O Cortiço", "Aluísio Azevedo", 1890));
        biblioteca.cadastrarLivro(new Livro("978-85-03", "Vidas Secas", "Graciliano Ramos", 1938));

        biblioteca.cadastrarUsuario(new Aluno("A1", "Ana Souza", "ana@email.com", "2024001"));
        biblioteca.cadastrarUsuario(new Professor("P1", "Carlos Lima", "carlos@email.com", "Letras"));
    }

    private static void cadastrarLivro() {

        System.out.println(" ===== Cadastrar livro =====");

        System.out.print("Isbn: ");
        String isbn = sc.nextLine();
        System.out.print("Titulo: ");
        String titulo = sc.nextLine();
        System.out.print("Autor: ");
        String autor = sc.nextLine();
        System.out.print("Ano: ");
        int ano = sc.nextInt();

        Livro livro = new Livro(isbn, titulo, autor, ano);
        biblioteca.cadastrarLivro(livro);

        System.out.println("Livro Cadastrado com Sucesso: " + livro);

    }

    private static void listarLivros() {
        System.out.println(" ===== Livros =====");
        for (Livro livro : biblioteca.listarLivros()) {
            System.out.println(livro);
        }
    }

    private static void buscarLivros() {
        System.out.println(" ===== Buscar livro =====");
        System.out.print("Titulo ou Autor do Livro: ");
        String buscar = sc.nextLine();
        for (Livro liv : biblioteca.buscarLivros(buscar)) {
            System.out.println(liv);
        }
    }

    private static void cadastrarUsuario() {

        System.out.println(" ===== Cadastrar usuário =====");
        System.out.println("""
                1 - Professor
                2 - Aluno
                """);
        System.out.print("Escolha: ");
        int escolha = sc.nextInt();
        sc.nextLine();
        Usuario usuario;

        switch (escolha) {
            case 1 -> {
                System.out.print("Id: ");
                String id = sc.nextLine();
                System.out.print("Nome: ");
                String nome = sc.nextLine();
                System.out.print("E-mail: ");
                String email = sc.nextLine();
                System.out.print("Departamento: ");
                String departamento = sc.nextLine();

                usuario = new Professor(id, nome, email, departamento);
                biblioteca.cadastrarUsuario(usuario);
                System.out.println("Usuario Cadastrado com Sucesso: " + usuario);
            }
            case 2 -> {
                System.out.print("Id: ");
                String id = sc.nextLine();
                System.out.print("Nome: ");
                String nome = sc.nextLine();
                System.out.print("E-mail: ");
                String email = sc.nextLine();
                System.out.print("Matricula: ");
                String matricula = sc.nextLine();

                usuario = new Aluno(id, nome, email, matricula);
                biblioteca.cadastrarUsuario(usuario);
                System.out.println("Usuario Cadastrado com Sucesso: " + usuario);
            }
            default -> System.out.println("Opção invalida");

        }

    }

    private static void listarUsuarios() {
        System.out.println(" ===== Usuários =====");
        for (Usuario usuario : biblioteca.listarUsuarios()) {
            System.out.println(usuario);
        }
    }

    private static void emprestarLivro() {
        System.out.println(" ===== Emprestar livro =====");
        System.out.print("Codigo do Livro (Isbn): ");
        String isbn = sc.nextLine();
        System.out.print("Id do Usuario: ");
        String idUsuario = sc.nextLine();

        Emprestimo emprestimo = biblioteca.emprestar(isbn, idUsuario);

        System.out.println("Emprestimo Realizado com Sucesso: " + emprestimo);
    }

    private static void devolverLivro() {
        System.out.println(" ===== Devolver livro =====");
        System.out.print("Codigo do Livro (Isbn): ");
        String isbn = sc.nextLine();
        double multa = biblioteca.devolver(isbn);
        if (multa > 0.0) {
            System.out.println("Usuário tem multa a pagar, devido ao atraso:" + multa);
        } else {
            System.out.println("Livro devolvido, Usuário sem multas a pagar: ");
        }
    }

    private static void emprestimosAtivos() {
        System.out.println(" ===== Listar empréstimos ativos =====");
        for (Emprestimo emprestimo : biblioteca.listarEmprestimosAtivos()) {
            System.out.println(emprestimo);
        }
    }

    public static void main(String[] args) {
        carregarDadosIniciais();
        int opcao = -1;

        do {
            exibirMenu();

            try {
                System.out.print("Escolha: ");
                opcao = sc.nextInt();
                sc.nextLine();

                switch (opcao) {

                    case 1 -> cadastrarLivro();
                    case 2 -> listarLivros();
                    case 3 -> buscarLivros();
                    case 4 -> cadastrarUsuario();
                    case 5 -> listarUsuarios();
                    case 6 -> emprestarLivro();
                    case 7 -> devolverLivro();
                    case 8 -> emprestimosAtivos();
                    case 0 -> System.out.println("Encerrando o Sistema");
                    default -> System.out.println("Opção invalida");
                }
            } catch (BibliotecaException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida! Digite apenas numeros inteiros.");
                sc.nextLine();
            }

        } while (opcao != 0);

    }
}
