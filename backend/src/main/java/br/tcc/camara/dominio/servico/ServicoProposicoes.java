package br.tcc.camara.dominio.servico;

import br.tcc.camara.dominio.modelo.CriteriosBusca;
import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.servico.externo.camara.ClienteApiCamara;
import br.tcc.camara.infraestrutura.excecao.FonteIndisponivelException;
import br.tcc.camara.infraestrutura.excecao.ProposicaoNaoEncontradaException;
import br.tcc.camara.infraestrutura.repositorio.RepositorioProposicoes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoProposicoes {

    private final ClienteApiCamara clienteCamara;
    private final RepositorioProposicoes repositorio;
    private final ServicoHistorico servicoHistorico;

    public List<Proposicao> buscar(CriteriosBusca criterios) {
        try {
            return clienteCamara.pesquisar(criterios);
        } catch (FonteIndisponivelException indisponivel) {
            return repositorio.pesquisar(criterios);
        }
    }

    public Proposicao consultar(Long id) {
        Proposicao proposicao = atualizarDaCamara(id);
        servicoHistorico.registrar(id);
        return proposicao;
    }

    public Proposicao obter(Long id) {
        return repositorio.findById(id).orElseGet(() -> salvar(buscarNaCamara(id)));
    }

    private Proposicao atualizarDaCamara(Long id) {
        try {
            return salvar(buscarNaCamara(id));
        } catch (FonteIndisponivelException indisponivel) {
            return repositorio.findById(id).orElseThrow(() -> indisponivel);
        }
    }

    private Proposicao buscarNaCamara(Long id) {
        return clienteCamara.buscarPorId(id).orElseThrow(() -> new ProposicaoNaoEncontradaException(id));
    }

    private Proposicao salvar(Proposicao recente) {
        Proposicao proposicao = repositorio.findById(recente.getId())
            .map(salva -> {
                salva.atualizarCom(recente);
                return salva;
            })
            .orElse(recente);
        return repositorio.save(proposicao);
    }
}
