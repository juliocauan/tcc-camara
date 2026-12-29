package br.tcc.camara.aplicacao.dto;

import java.util.List;

public record ResumoDto(
    String resumoSimples,
    String oQueMuda,
    String quemEAfetado,
    String comoSeraAplicada,
    List<ImpactoDto> impactos,
    List<TermoDto> termosExplicados,
    String aviso
) {
    public static final String AVISO =
        "Resumo gerado por inteligência artificial a partir do texto oficial. Pode conter erros: na dúvida, confira a ementa.";
}
