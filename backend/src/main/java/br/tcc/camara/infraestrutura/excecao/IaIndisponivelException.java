package br.tcc.camara.infraestrutura.excecao;

public class IaIndisponivelException extends RuntimeException {
    public IaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
