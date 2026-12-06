package br.com.mimhabibli.service;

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
        if(livros.contains(livro) == true){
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
}
