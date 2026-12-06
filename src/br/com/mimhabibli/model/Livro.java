package br.com.mimhabibli.model;

import java.util.Objects;

public class Livro implements Identificavel{


    // Atributos
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final int ano;
    private StatusLivro status;

    
    // Construtor
    public Livro(String isbn, String titulo, String autor, int ano){
        // Argumentos invalidos / Validação
        if (isbn == null || isbn.isBlank()){
            throw new IllegalArgumentException("O isbn é obrigatorio");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O titulo é obrigatorio");
        }
        if(autor == null || autor.isBlank()){
            throw new IllegalArgumentException("O nome do autor é obrigatorio");
        }
        if (ano > java.time.Year.now().getValue() || ano <= 0) {
            throw new IllegalArgumentException("O ano invalido: O ano deve ser menor ou igual ao atual");
        }
    
        this.isbn = isbn.trim().toUpperCase();
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.status = StatusLivro.DISPONIVEL;

    }// encapsulamento
    public String getIsbn(){
        return isbn;
    }
    public String getTitulo(){
        return titulo;
    }
    public String getAutor(){
        return autor;
    }
    public int getAno(){
        return ano;
    }
    // Metodos
    public boolean estaDisponivel(){
        return status == StatusLivro.DISPONIVEL;
    }
    public void emprestar(){
        //guard clause
        if (!estaDisponivel()){
            // Estado invalido
            throw new IllegalStateException("O livro em questão não está disponivel para empréstimo no momento");
        }
        status = StatusLivro.EMPRESTADO;
        
    }
    public void devolver(){
        if(estaDisponivel()){
            throw new IllegalStateException("O livro já está disponivel");
        }
        status = StatusLivro.DISPONIVEL;
    }
    @Override
    public String getId(){
    return isbn;
    }
    @Override 
    public boolean equals(Object o){
        // Se a referencia for a mesma retorne True
        if(this == o){
            return true;
        }
        // se objeto for nulo ou de classes difrentes retorna false
        if(o == null || getClass() != o.getClass()){
        return false;
        }
        // objeto
        Livro outro = (Livro) o;
        // comparação de conteudo
        return Objects.equals(isbn, outro.isbn);
        
    }
    @Override
    public int hashCode(){

        return Objects.hashCode(isbn);
    }
    @Override 
    public String toString(){
        return "[" + isbn + "] " + titulo +  " - " + autor + " ("+ano+")" + " - " + status;
    }
}
