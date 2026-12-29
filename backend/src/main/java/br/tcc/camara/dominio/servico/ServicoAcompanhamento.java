package br.tcc.camara.dominio.servico;

import br.tcc.camara.dominio.modelo.ProposicaoAcompanhada;
import br.tcc.camara.infraestrutura.excecao.ProposicaoNaoEncontradaException;
import br.tcc.camara.infraestrutura.repositorio.RepositorioProposicoes;
import br.tcc.camara.infraestrutura.repositorio.RepositorioProposicoesAcompanhadas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoAcompanhamento {

    private final RepositorioProposicoesAcompanhadas repositorio;
    private final RepositorioProposicoes repositorioProposicoes;
    private final Clock relogio;

    @Transactional
    public void acompanhar(Long idProposicao) {
        if (!repositorioProposicoes.existsById(idProposicao)) {
            throw new ProposicaoNaoEncontradaException(idProposicao);
        }
        if (!repositorio.existsById(idProposicao)) {
            repositorio.save(new ProposicaoAcompanhada(repositorioProposicoes.getReferenceById(idProposicao),
                Instant.now(relogio)));
        }
    }

    @Transactional
    public void deixarDeAcompanhar(Long idProposicao) {
        repositorio.deleteById(idProposicao);
    }

    @Transactional(readOnly = true)
    public boolean estaAcompanhada(Long idProposicao) {
        return repositorio.existsById(idProposicao);
    }

    @Transactional(readOnly = true)
    public List<ProposicaoAcompanhada> listar() {
        return repositorio.findAllByOrderByAcompanhadaDesdeDesc();
    }
}
