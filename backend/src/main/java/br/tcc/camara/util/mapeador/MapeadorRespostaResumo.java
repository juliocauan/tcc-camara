package br.tcc.camara.util.mapeador;

import br.tcc.camara.dominio.modelo.Certeza;
import br.tcc.camara.dominio.modelo.ImpactoArea;
import br.tcc.camara.dominio.modelo.ResumoLinguagemSimples;
import br.tcc.camara.dominio.modelo.TermoExplicado;
import br.tcc.camara.dominio.servico.externo.jurema.dto.RespostaResumoDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MapeadorRespostaResumo {

    public static ResumoLinguagemSimples paraEntidade(Long idProposicao, RespostaResumoDto resposta) {
        if (resposta == null) {
            throw new IllegalArgumentException("resposta do modelo ilegível");
        }
        List<ImpactoArea> impactos = vazioSeNulo(resposta.impactos()).stream()
            .filter(impacto -> impacto.area() != null && impacto.descricao() != null)
            .map(impacto -> new ImpactoArea(impacto.area(), impacto.descricao(),
                Objects.requireNonNullElse(impacto.certeza(), Certeza.BAIXA)))
            .toList();
        List<TermoExplicado> termos = vazioSeNulo(resposta.termosExplicados()).stream()
            .filter(termo -> termo.termo() != null && termo.explicacao() != null)
            .map(termo -> new TermoExplicado(termo.termo(), termo.explicacao()))
            .toList();
        return new ResumoLinguagemSimples(idProposicao, resposta.resumoSimples(), resposta.oQueMuda(),
            resposta.quemEAfetado(), resposta.comoSeraAplicada(), impactos, termos);
    }

    private static <T> List<T> vazioSeNulo(List<T> lista) {
        return lista == null ? List.of() : lista;
    }
}
