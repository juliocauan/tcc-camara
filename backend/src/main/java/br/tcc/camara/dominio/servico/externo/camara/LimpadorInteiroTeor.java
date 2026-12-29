package br.tcc.camara.dominio.servico.externo.camara;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//TODO ainda vai precisar
final class LimpadorInteiroTeor {

    private static final Pattern TRECHOS_CARIMBO = Pattern.compile("\\*CD\\d+\\*|\\b[A-Z]{2,6} n\\.\\s?\\d+/\\d{4}\\b");
    private static final List<Pattern> CABECALHOS = List.of(
            Pattern.compile("^Apresentação: .*"),
            Pattern.compile("^LexEdit$"),
            Pattern.compile("^Assinado eletronicamente pel.*"),
            Pattern.compile("^Para verificar a(s)? assinatura(s)?, acesse .*"),
            Pattern.compile("^\\d{1,3}$"));
    private static final Pattern LINHAS_EM_BRANCO_SEGUIDAS = Pattern.compile("\\n{3,}");
    private static final Pattern ESPACOS_SEGUIDOS = Pattern.compile(" {2,}");
    private static final int MINIMO_PAGINAS_PARA_REPETICAO = 3;
    private static final int MINIMO_CARACTERES_PARA_REPETICAO = 8;

    private LimpadorInteiroTeor() {
    }

    static String limpar(List<String> paginas) {
        Map<String, Long> paginasPorLinha = paginas.stream()
                .flatMap(pagina -> linhas(pagina).distinct())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        boolean detectarRepeticao = paginas.size() >= MINIMO_PAGINAS_PARA_REPETICAO;
        String texto = paginas.stream()
                .flatMap(LimpadorInteiroTeor::linhas)
                .filter(linha -> !ehCabecalho(linha))
                .filter(linha -> !detectarRepeticao || linha.length() < MINIMO_CARACTERES_PARA_REPETICAO
                        || paginasPorLinha.get(linha) * 2 <= paginas.size())
                .collect(Collectors.joining("\n"));
        return LINHAS_EM_BRANCO_SEGUIDAS.matcher(texto).replaceAll("\n\n").strip();
    }

    private static Stream<String> linhas(String pagina) {
        return Arrays.stream(pagina.split("\\R"))
                .map(linha -> TRECHOS_CARIMBO.matcher(linha).replaceAll("").strip())
                .map(linha -> ESPACOS_SEGUIDOS.matcher(linha).replaceAll(" "));
    }

    private static boolean ehCabecalho(String linha) {
        return CABECALHOS.stream().anyMatch(padrao -> padrao.matcher(linha).matches());
    }
}
