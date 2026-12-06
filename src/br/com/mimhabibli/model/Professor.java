package br.com.mimhabibli.model;

public class Professor extends Usuario{
    private final String departamento;

    public Professor(String id, String nome, String email, String departamento){
        super(id, nome, email);

        if(departamento == null || departamento.isBlank()){
            throw new IllegalArgumentException("O registro do departamento é obrigatorio");
        }
        this.departamento = departamento;
    }
    public String getDepartamento(){
        return departamento;
    }
    @Override
    public int getLimiteLivros(){
        return 5;
    }
    @Override
    public int getPrazoDias(){
        return 14;
    }
    @Override
    public double getMultaPorDia(){
        return 0.5;
    }
    @Override
    public String toString(){
        return super.toString() + " [" + departamento + "]";
    }
}
