package br.tcc.camara.dominio.servico;

import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.ResumoLinguagemSimples;
import br.tcc.camara.dominio.servico.externo.camara.LeitorInteiroTeor;
import br.tcc.camara.dominio.servico.externo.jurema.ResumidorJurema;
import br.tcc.camara.infraestrutura.repositorio.RepositorioResumos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServicoResumos {

    private final RepositorioResumos repositorio;
    private final ServicoProposicoes servicoProposicoes;
    private final LeitorInteiroTeor leitorInteiroTeor;
    private final ResumidorJurema resumidor;

    public Optional<ResumoLinguagemSimples> consultar(Long idProposicao) {
        return repositorio.findById(idProposicao);
    }

    public ResumoLinguagemSimples resumir(Long idProposicao) {
        return repositorio.findById(idProposicao).orElseGet(() -> gerar(idProposicao));
    }

    private ResumoLinguagemSimples gerar(Long idProposicao) {
        Proposicao proposicao = servicoProposicoes.obter(idProposicao);
        String inteiroTeor = leitorInteiroTeor.obterTexto(proposicao.getUrlInteiroTeor()).orElse("");
        return repositorio.save(resumidor.resumir(proposicao, inteiroTeor));
    }
}
