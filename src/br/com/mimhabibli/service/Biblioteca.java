package br.com.mimhabibli.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import br.com.mimhabibli.model.Livro;
import br.com.mimhabibli.model.Usuario;
import br.com.mimhabibli.model.Emprestimo;
import br.com.mimhabibli.exception.*;

public class Biblioteca {

    private final List<Livro> livros = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public void cadastrarLivro(Livro livro){
        if(livros.contains(livro)){
            throw new CadastroRepetidoException("Livro já cadastrado");
        }
        livros.add(livro);
    }
    public void cadastrarUsuario(Usuario usuario){
        for (Usuario usu : usuarios){ // for-each
            if(usu.getId().equals(usuario.getId())){
                throw new CadastroRepetidoException("Usuario já cadastrado");
            }
        }
        usuarios.add(usuario);
    }
    public List<Livro> listarLivros(){
        return Collections.unmodifiableList(new ArrayList<>(livros));
    }
    public List<Livro> buscarLivros(String termo){
        List<Livro> livrosEncontrados = new ArrayList<>();
        String termoMinusculo = termo.toLowerCase();

        for(Livro livro: livros){
            if(livro.getAutor().toLowerCase().contains(termoMinusculo ) || livro.getTitulo().toLowerCase().contains(termoMinusculo )){
                livrosEncontrados.add(livro);
            }
        }
        return livrosEncontrados;
    }
    public List<Usuario> listarUsuarios(){
        return new ArrayList<>(usuarios);
    }
    public Livro buscarLivroPorIsbn(String isbn){
        String isbnPadrao = isbn.trim();//remoção de espaços.
        for(Livro livro: livros){
            if(livro.getIsbn().equalsIgnoreCase(isbnPadrao)){
                return livro;
            }
        }
        throw new RegistroNaoEncontradoException("Livro não localizado");
    }
    public Usuario buscarUsuarioPorId(String id){
        String idPadrao = id.trim();
        for(Usuario usuario: usuarios){
            if(usuario.getId().equalsIgnoreCase(idPadrao)){
                return usuario;
            }
        }
        throw new RegistroNaoEncontradoException("ID não localizado");
    }
    public long contarEmprestimosAtivos(Usuario usuario){

        long qtdEmprestimoAtivo = 0;

        for(Emprestimo emprestimo: emprestimos){
            if(emprestimo.estaAtivo() && emprestimo.getUsuario().getId().equals(usuario.getId())){
                qtdEmprestimoAtivo++;
            }
        }
        return qtdEmprestimoAtivo;
    }
    public Emprestimo emprestar(String isbn, String idUsuario){

        Livro livro = buscarLivroPorIsbn(isbn);
        Usuario usuario = buscarUsuarioPorId(idUsuario);

        if(!livro.estaDisponivel()){
            throw new LivroIndisponivelException("O livro esta indisponivel");
        }
        if(contarEmprestimosAtivos(usuario) >= usuario.getLimiteLivros()) {
            throw new LimiteEmprestimosException("Usuario atingiu o limite de emprestimos");
        }
        
        livro.emprestar();

        Emprestimo emprestimo = new Emprestimo(livro, usuario, LocalDate.now());
        
        emprestimos.add(emprestimo);

        return emprestimo;
    }
    
    public List<Emprestimo> listarEmprestimosAtivos(){
        List<Emprestimo> emprestimosAtivos = new ArrayList<>();
        for(Emprestimo emprestimo: emprestimos){
            if(emprestimo.estaAtivo()){
                emprestimosAtivos.add(emprestimo);
                }
        }
        return emprestimosAtivos;

    }
    public double devolver(String isbn){
        String isbnPadrao = isbn.trim();
        for(Emprestimo emprestimo: listarEmprestimosAtivos()){
            if(emprestimo.getLivro().getIsbn().equalsIgnoreCase(isbnPadrao)){
                emprestimo.getLivro().devolver();
                emprestimo.registrarDevolucao(LocalDate.now());
                return emprestimo.calcularMulta();
            }
        }
        throw new RegistroNaoEncontradoException("Isbn não localizado");
        
    }
}


