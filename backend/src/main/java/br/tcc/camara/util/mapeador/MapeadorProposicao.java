package br.tcc.camara.util.mapeador;

import br.tcc.camara.aplicacao.dto.DetalhesProposicaoDto;
import br.tcc.camara.aplicacao.dto.ItemAcompanhadaDto;
import br.tcc.camara.aplicacao.dto.ItemHistoricoDto;
import br.tcc.camara.aplicacao.dto.ItemProposicaoDto;
import br.tcc.camara.aplicacao.dto.PaginaProposicoesDto;
import br.tcc.camara.dominio.modelo.ConsultaRecente;
import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.ProposicaoAcompanhada;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface MapeadorProposicao {

    MapeadorProposicao INSTANCIA = Mappers.getMapper(MapeadorProposicao.class);

    @Mapping(target = "itens", source = "proposicoes")
    PaginaProposicoesDto paraPagina(List<Proposicao> proposicoes, int pagina);

    ItemProposicaoDto paraItem(Proposicao proposicao);

    @Mapping(target = "id", source = "proposicao.id")
    DetalhesProposicaoDto paraDetalhes(Proposicao proposicao, boolean acompanhada);

    List<ItemAcompanhadaDto> paraItensAcompanhadas(List<ProposicaoAcompanhada> acompanhadas);

    List<ItemHistoricoDto> paraItensHistorico(List<ConsultaRecente> consultas);
}
