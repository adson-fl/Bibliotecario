package br.com.mimhabibli.model;

public class Aluno extends Usuario{

    private final String matricula;

    public Aluno(String id, String nome, String email, String matricula){
        super(id, nome, email);

        if(matricula == null || matricula.isBlank()){
            throw new IllegalArgumentException("O campo Matricula é obrigatorio");
        }
        this.matricula = matricula;
    }
    public String getMatricula(){
        return matricula;
    }
    @Override
    public int getLimiteLivros(){
        return 3;
    }
    @Override
    public int getPrazoDias(){
        return 7;
    }
    @Override
    public double getMultaPorDia(){
        return 1.0;
    }
    @Override
    public String toString(){
        return super.toString() + " [" + matricula + "]";
    }

    
}
