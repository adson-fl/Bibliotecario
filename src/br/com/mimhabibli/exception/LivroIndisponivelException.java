package br.com.mimhabibli.exception;

public class LivroIndisponivelException extends BibliotecaException {
    
    public LivroIndisponivelException(String mensagem){
        super(mensagem);
    }
}
