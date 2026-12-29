package br.tcc.camara.infraestrutura.excecao;

public class ChaveIaAusenteException extends RuntimeException {
    public ChaveIaAusenteException() {
        super("A chave de acesso da IA não foi configurada");
    }
}
