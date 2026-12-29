package br.tcc.camara.dominio.servico;

import br.tcc.camara.dominio.modelo.ConsultaRecente;
import br.tcc.camara.infraestrutura.repositorio.RepositorioConsultasRecentes;
import br.tcc.camara.infraestrutura.repositorio.RepositorioProposicoes;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoHistorico {

    private static final int MAXIMO_CONSULTAS = 50;

    private final RepositorioConsultasRecentes repositorio;
    private final RepositorioProposicoes repositorioProposicoes;
    private final Clock relogio;

    @Transactional
    public void registrar(Long idProposicao) {
        Instant agora = Instant.now(relogio);
        repositorio.findById(idProposicao).ifPresentOrElse(
            consulta -> consulta.registrarNovaConsulta(agora),
            () -> repositorio.save(new ConsultaRecente(repositorioProposicoes.getReferenceById(idProposicao), agora)));
    }

    @Transactional(readOnly = true)
    public List<ConsultaRecente> listarRecentes() {
        return repositorio.findAllByOrderByConsultadaEmDesc(Limit.of(MAXIMO_CONSULTAS));
    }

    @Transactional
    public void limpar() {
        repositorio.deleteAllInBatch();
    }
}
