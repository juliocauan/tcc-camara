package br.tcc.camara.infraestrutura.repositorio;

import br.tcc.camara.dominio.modelo.CriteriosBusca;
import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.TipoProposicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public interface RepositorioProposicoes extends JpaRepository<Proposicao, Long> {

    default List<Proposicao> pesquisar(CriteriosBusca criterios) {
        return pesquisarComFiltros(
            criterios.tiposBuscados().stream().map(TipoProposicao::name).toList(),
            criterios.filtroNumero().orElse(null),
            criterios.filtroAno().orElse(null),
            criterios.filtroPalavrasChave().map(RepositorioProposicoes::paraConsultaFts).orElse(null),
            criterios.itensPorPagina(),
            criterios.deslocamento());
    }

    @Query(nativeQuery = true, value = """
            SELECT p.* FROM proposicao p
            WHERE p.tipo IN (:tipos)
              AND (:numero IS NULL OR p.numero = :numero)
              AND (:ano IS NULL OR p.ano = :ano)
              AND (:consultaFts IS NULL
                   OR p.id IN (SELECT rowid FROM proposicao_fts WHERE proposicao_fts MATCH :consultaFts))
            ORDER BY p.apresentada_em DESC, p.id DESC
            LIMIT :limite OFFSET :deslocamento
            """)
    List<Proposicao> pesquisarComFiltros(
        Collection<String> tipos,
        Integer numero,
        Integer ano,
        String consultaFts,
        int limite,
        int deslocamento);

    private static String paraConsultaFts(String palavrasChave) {
        return Arrays.stream(palavrasChave.split("\\s+"))
            .map(palavra -> palavra.replace("\"", ""))
            .filter(palavra -> !palavra.isBlank())
            .map(palavra -> "\"" + palavra + "\"")
            .collect(Collectors.joining(" "));
    }
}
