package br.com.mimhabibli.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {
    private final Livro livro;
    private final Usuario usuario;
    private final LocalDate dtEmprestimo;
    private final LocalDate dtPrevisto;
    private LocalDate dtDevolucao = null;

    public Emprestimo(Livro livro, Usuario usuario, LocalDate dtEmprestimo){

        this.livro = livro;
        this.usuario = usuario;
        this.dtEmprestimo = dtEmprestimo;
        this.dtPrevisto = dtEmprestimo.plusDays(usuario.getPrazoDias());
    }

    public  Livro getLivro(){
        return livro;
    }
    public  Usuario getUsuario(){
        return usuario;
    }
    public  LocalDate getDtEmprestimo(){
        return dtEmprestimo;
    }
    public  LocalDate getDtPrevisto(){
        return dtPrevisto;
    }
    
    public boolean estaAtivo(){
        return dtDevolucao == null;
    }
    public void registrarDevolucao(LocalDate data){//retorno
        if(!estaAtivo()){
            throw new IllegalStateException("O Emprestimo já foi encerrado");
        }
        dtDevolucao = data;
    }
    public long diasDeAtraso(){
        LocalDate dtReferencia;
        if (estaAtivo() == true) {
            dtReferencia = LocalDate.now();
        }
        else{
            dtReferencia = dtDevolucao;
        }
        long dias = ChronoUnit.DAYS.between(dtPrevisto, dtReferencia); // calculo de diferencia
        return Math.max(0, dias); // se dias for negativo retorna zero
    }
    public double calcularMulta(){
        return diasDeAtraso() * usuario.getMultaPorDia();
    }
    private String mensagemDoEstaAtivo(){
        String texto;
        if(estaAtivo() == true){
            texto = "Emprestado";
        }
        else{
            texto = "Devolvido";
        }
        return texto;
    }
    private String mesagenDevolucao(){
        String texto;
        if(dtDevolucao == null){
            texto = "Ainda não devolvido";
        }
        else{
            texto = dtDevolucao.toString();
        }
        return texto;
    }

    @Override
    public String toString(){
        return "[ " + livro + " ] " +  "[ " + usuario + " ]" + 
        " Emprestado em: " + dtEmprestimo + ", " + 
        "Prazo de devolução: " + dtPrevisto +", " +
        "Devolveu no dia: " + mesagenDevolucao() +", "+
        mensagemDoEstaAtivo();
    }

}
