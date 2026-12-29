package br.tcc.camara.infraestrutura.excecao;

public class ChaveIaInvalidaException extends RuntimeException {
    public ChaveIaInvalidaException(Throwable causa) {
        super("A IA recusou a chave de acesso", causa);
    }
}
