package br.tcc.camara.util;

import br.tcc.camara.dominio.modelo.TermoExplicado;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MarcadorTermos {

    private static final Pattern MARCAS_DIACRITICAS = Pattern.compile("\\p{M}+");
    private static final Pattern FORA_DO_IDENTIFICADOR = Pattern.compile("[^a-z0-9]+");
    private static final Pattern ESPACOS = Pattern.compile("\\s+");
    private static final String SEM_LETRA_ANTES = "(?<![\\p{L}\\p{N}])";
    private static final String SEM_LETRA_DEPOIS = "(?![\\p{L}\\p{N}])";

    public static Map<TermoExplicado, String> identificar(List<TermoExplicado> termos) {
        Map<TermoExplicado, String> ids = new LinkedHashMap<>();
        Set<String> usados = new HashSet<>();
        Set<String> termosVistos = new HashSet<>();
        for (TermoExplicado termo : termos) {
            if (!termosVistos.add(normalizar(termo.termo()))) {
                continue;
            }
            String base = paraIdentificador(termo.termo());
            String id = base;
            for (int sufixo = 2; !usados.add(id); sufixo++) {
                id = base + "-" + sufixo;
            }
            ids.put(termo, id);
        }
        return ids;
    }

    public static String marcar(String texto, Map<TermoExplicado, String> ids) {
        if (texto == null || texto.isBlank() || ids.isEmpty()) {
            return texto;
        }
        Map<String, String> idPorTermo = new LinkedHashMap<>();
        ids.forEach((termo, id) -> idPorTermo.put(normalizar(termo.termo()), id));
        String alternativas = idPorTermo.keySet().stream()
                .filter(termo -> !termo.isEmpty())
                .sorted(Comparator.comparingInt(String::length).reversed())
                .map(termo -> ESPACOS.splitAsStream(termo).map(Pattern::quote).collect(Collectors.joining("\\s+")))
                .collect(Collectors.joining("|"));
        if (alternativas.isEmpty()) {
            return texto;
        }
        Matcher ocorrencia = Pattern.compile(SEM_LETRA_ANTES + "(?:" + alternativas + ")" + SEM_LETRA_DEPOIS,
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(texto);
        return ocorrencia.replaceAll(encontrado -> Matcher.quoteReplacement(
                "<termo id=\"" + idPorTermo.get(normalizar(encontrado.group())) + "\">" + encontrado.group() + "</termo>"));
    }

    private static String normalizar(String termo) {
        return ESPACOS.matcher(termo.strip()).replaceAll(" ").toLowerCase(Locale.ROOT);
    }

    private static String paraIdentificador(String termo) {
        String semAcento = MARCAS_DIACRITICAS.matcher(Normalizer.normalize(termo, Normalizer.Form.NFD)).replaceAll("");
        String id = FORA_DO_IDENTIFICADOR.matcher(semAcento.toLowerCase(Locale.ROOT)).replaceAll("-")
                .replaceAll("^-|-$", "");
        return id.isEmpty() ? "termo" : id;
    }
}
