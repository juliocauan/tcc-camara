package br.tcc.camara.infraestrutura.excecao;

public class FalhaGeracaoResumoException extends RuntimeException {
    public FalhaGeracaoResumoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
