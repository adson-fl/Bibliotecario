package br.com.mimhabibli.model;

public abstract class Usuario implements Identificavel {

    private final String id;
    private  String nome;
    private  String email;

    protected Usuario(String id, String nome, String email){

        if(id == null || id.isBlank()){
            throw new IllegalArgumentException("O campo id deve ser preenchido");
        }
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("O campo nome não pode ser vaziu");
        }
        if(email == null || email.isBlank()){
            throw new IllegalArgumentException("O campo email deve ser preenchido");
        }
        // Percorro A etsring por meio do metodo contains presente na class Estring atraz do @
        if(!email.contains("@")){
            throw new IllegalArgumentException("E-mail invalido: não possui o @");
        }

        this.id = id.trim().toUpperCase();
        this.nome = nome;
        this.email = email;
    }
    @Override 
    public String getId(){
        return id;
    }
    public String getNome(){
        return nome;
    }
    public String getEmail(){
        return email;
    }
    public String getTipo(){ // retorna o nome da Class Profesor || aluno
        return getClass().getSimpleName();
    }

    public abstract int getLimiteLivros();

    public abstract int getPrazoDias();

    public abstract double getMultaPorDia();

    @Override 
    public String toString(){
        return getTipo() +": "
        + " [" + id + "]" + " - " + nome + " - " + email;
    }
}
