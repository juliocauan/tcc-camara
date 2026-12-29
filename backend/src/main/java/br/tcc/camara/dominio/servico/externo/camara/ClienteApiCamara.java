package br.tcc.camara.dominio.servico.externo.camara;

import br.tcc.camara.dominio.modelo.CriteriosBusca;
import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.TipoProposicao;
import br.tcc.camara.dominio.servico.externo.camara.dto.ProposicaoCamaraDto;
import br.tcc.camara.dominio.servico.externo.camara.dto.RespostaCamaraDto;
import br.tcc.camara.infraestrutura.excecao.FonteIndisponivelException;
import br.tcc.camara.util.mapeador.MapeadorProposicaoCamara;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ClienteApiCamara {

    private static final ParameterizedTypeReference<RespostaCamaraDto<List<ProposicaoCamaraDto>>> LISTA_PROPOSICOES =
        new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<RespostaCamaraDto<ProposicaoCamaraDto>> PROPOSICAO =
        new ParameterizedTypeReference<>() {};
    private static final MapeadorProposicaoCamara MAPEADOR = MapeadorProposicaoCamara.INSTANCIA;

    @Qualifier("clienteCamara")
    private final RestClient restClient;

    public List<Proposicao> pesquisar(CriteriosBusca criterios) {
        try {
            RespostaCamaraDto<List<ProposicaoCamaraDto>> resposta = restClient.get()
                .uri(construtor -> uriBusca(construtor, criterios))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(LISTA_PROPOSICOES);
            if (resposta == null || resposta.dados() == null) {
                return List.of();
            }
            return resposta.dados().stream()
                .filter(MapeadorProposicaoCamara::ehProposicaoPrincipal)
                .map(MAPEADOR::paraEntidade)
                .toList();
        } catch (RestClientException falha) {
            throw new FonteIndisponivelException("A busca na API da Câmara falhou", falha);
        }
    }

    public Optional<Proposicao> buscarPorId(Long id) {
        try {
            RespostaCamaraDto<ProposicaoCamaraDto> resposta = restClient.get()
                .uri("/proposicoes/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(PROPOSICAO);
            return Optional.ofNullable(resposta)
                .map(RespostaCamaraDto::dados)
                .filter(MapeadorProposicaoCamara::ehProposicaoPrincipal)
                .map(MAPEADOR::paraEntidade);
        } catch (HttpClientErrorException.NotFound naoEncontrada) {
            return Optional.empty();
        } catch (HttpClientErrorException erroCliente) {
            throw new FonteIndisponivelException("A API da Câmara recusou a requisição", erroCliente);
        } catch (RestClientException falha) {
            throw new FonteIndisponivelException("A consulta à API da Câmara falhou", falha);
        }
    }

    private static URI uriBusca(UriBuilder construtor, CriteriosBusca criterios) {
        String siglasTipo = criterios.tiposBuscados().stream()
            .map(TipoProposicao::name)
            .collect(Collectors.joining(","));
        construtor.path("/proposicoes")
            .queryParam("pagina", criterios.pagina())
            .queryParam("itens", criterios.itensPorPagina())
            .queryParam("ordem", "DESC")
            .queryParam("ordenarPor", "id")
            .queryParam("siglaTipo", siglasTipo);
        criterios.filtroNumero().ifPresent(numero -> construtor.queryParam("numero", numero));
        criterios.filtroAno().ifPresent(ano -> construtor.queryParam("ano", ano));
        criterios.filtroPalavrasChave().ifPresent(palavras -> construtor.queryParam("keywords", palavras));
        return construtor.build();
    }
}
