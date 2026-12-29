package br.tcc.camara.infraestrutura.excecao;

public class ProposicaoNaoEncontradaException extends RuntimeException {
    public ProposicaoNaoEncontradaException(Long id) {
        super("Proposição não encontrada: " + id);
    }
}
