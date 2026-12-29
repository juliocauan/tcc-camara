package br.tcc.camara.util.mapeador;

import br.tcc.camara.aplicacao.dto.ImpactoDto;
import br.tcc.camara.aplicacao.dto.ResumoDto;
import br.tcc.camara.aplicacao.dto.TermoDto;
import br.tcc.camara.dominio.modelo.ResumoLinguagemSimples;
import br.tcc.camara.dominio.modelo.TermoExplicado;
import br.tcc.camara.util.MarcadorTermos;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MapeadorResumo {

    public static ResumoDto paraDto(ResumoLinguagemSimples resumo) {
        Map<TermoExplicado, String> ids = MarcadorTermos.identificar(resumo.getTermosExplicados());
        return new ResumoDto(
            MarcadorTermos.marcar(resumo.getResumoSimples(), ids),
            MarcadorTermos.marcar(resumo.getOQueMuda(), ids),
            MarcadorTermos.marcar(resumo.getQuemEAfetado(), ids),
            MarcadorTermos.marcar(resumo.getComoSeraAplicada(), ids),
            resumo.getImpactos().stream()
                .map(impacto -> new ImpactoDto(impacto.area(), MarcadorTermos.marcar(impacto.descricao(), ids),
                    impacto.certeza().name()))
                .toList(),
            ids.entrySet().stream()
                .map(termo -> new TermoDto(termo.getValue(), termo.getKey().termo(), termo.getKey().explicacao()))
                .toList(),
            ResumoDto.AVISO);
    }
}
