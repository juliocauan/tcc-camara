package br.tcc.camara.aplicacao.controlador;

import br.tcc.camara.aplicacao.dto.DetalhesProposicaoDto;
import br.tcc.camara.aplicacao.dto.PaginaProposicoesDto;
import br.tcc.camara.aplicacao.dto.ResumoDto;
import br.tcc.camara.dominio.modelo.CriteriosBusca;
import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.servico.ServicoAcompanhamento;
import br.tcc.camara.dominio.servico.ServicoProposicoes;
import br.tcc.camara.dominio.servico.ServicoResumos;
import br.tcc.camara.util.mapeador.MapeadorProposicao;
import br.tcc.camara.util.mapeador.MapeadorResumo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/proposicoes")
public class ControladorProposicoes {

    private static final MapeadorProposicao MAPEADOR = MapeadorProposicao.INSTANCIA;

    private final ServicoProposicoes servicoProposicoes;
    private final ServicoAcompanhamento servicoAcompanhamento;
    private final ServicoResumos servicoResumos;

    @GetMapping
    public PaginaProposicoesDto buscar(@RequestParam(required = false) String tipo,
                                       @RequestParam(required = false) Integer numero,
                                       @RequestParam(required = false) Integer ano,
                                       @RequestParam(required = false) String palavrasChave,
                                       @RequestParam(defaultValue = "1") int pagina) {
        CriteriosBusca criterios = CriteriosBusca.de(tipo, numero, ano, palavrasChave, pagina);
        return MAPEADOR.paraPagina(servicoProposicoes.buscar(criterios), pagina);
    }

    @GetMapping("/{id}")
    public DetalhesProposicaoDto detalhar(@PathVariable long id) {
        Proposicao proposicao = servicoProposicoes.consultar(id);
        return MAPEADOR.paraDetalhes(proposicao, servicoAcompanhamento.estaAcompanhada(id));
    }

    @GetMapping("/{id}/resumo")
    public ResponseEntity<ResumoDto> consultarResumo(@PathVariable long id) {
        return ResponseEntity.of(servicoResumos.consultar(id).map(MapeadorResumo::paraDto));
    }

    @PostMapping("/{id}/resumo")
    public ResumoDto resumir(@PathVariable long id) {
        return MapeadorResumo.paraDto(servicoResumos.resumir(id));
    }
}
