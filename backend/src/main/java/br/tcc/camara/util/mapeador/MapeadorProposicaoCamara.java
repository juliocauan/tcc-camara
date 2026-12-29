package br.tcc.camara.util.mapeador;

import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.SituacaoProposicao;
import br.tcc.camara.dominio.modelo.TipoProposicao;
import br.tcc.camara.dominio.servico.externo.camara.dto.ProposicaoCamaraDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Mapper
public interface MapeadorProposicaoCamara {

    MapeadorProposicaoCamara INSTANCIA = Mappers.getMapper(MapeadorProposicaoCamara.class);

    static boolean ehProposicaoPrincipal(ProposicaoCamaraDto dto) {
        return dto.ano() > 0 && TipoProposicao.ehAcompanhado(dto.siglaTipo());
    }

    @Mapping(target = "tipo", source = "siglaTipo")
    @Mapping(target = "ementa", source = "ementa", qualifiedByName = "ementa")
    @Mapping(target = "palavrasChave", source = "keywords")
    @Mapping(target = "apresentadaEm", source = "dataApresentacao")
    @Mapping(target = "situacao", source = "statusProposicao", qualifiedByName = "situacaoDatada")
    Proposicao paraEntidade(ProposicaoCamaraDto dto);

    @Mapping(target = "descricao", source = "descricaoSituacao")
    @Mapping(target = "atualizadaEm", source = "dataHora")
    SituacaoProposicao paraSituacao(ProposicaoCamaraDto.StatusCamaraDto status);

    @Named("situacaoDatada")
    default SituacaoProposicao paraSituacaoDatada(ProposicaoCamaraDto.StatusCamaraDto status) {
        return status == null || lerDataHora(status.dataHora()) == null ? null : paraSituacao(status);
    }

    @Named("ementa")
    default String paraEmenta(String ementa) {
        return ementa == null ? "" : ementa.strip();
    }

    default TipoProposicao paraTipo(String sigla) {
        return TipoProposicao.de(sigla);
    }

    default LocalDateTime lerDataHora(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(valor);
        } catch (DateTimeParseException invalido) {
            return null;
        }
    }
}
