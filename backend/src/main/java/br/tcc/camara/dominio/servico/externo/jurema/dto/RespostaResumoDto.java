package br.tcc.camara.dominio.servico.externo.jurema.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.tcc.camara.dominio.modelo.Certeza;
import dev.langchain4j.model.output.structured.Description;

import java.util.List;

public record RespostaResumoDto(

        @Description("Resumo em linguagem simples, com no máximo 3 frases curtas em ordem direta")
        @JsonProperty(required = true)
        String resumoSimples,

        @Description("O que muda na prática se a proposta virar lei")
        @JsonProperty(required = true)
        String oQueMuda,

        @Description("Quem é afetado pela proposta")
        @JsonProperty(required = true)
        String quemEAfetado,

        @Description("Como a proposta pretende ser posta em prática")
        @JsonProperty(required = true)
        String comoSeraAplicada,

        @Description("Impactos prováveis por área; lista vazia se o texto não permitir afirmar")
        @JsonProperty(required = true)
        List<Impacto> impactos,

        @Description("Termos técnicos ou jurídicos do texto explicados em linguagem simples")
        @JsonProperty(required = true)
        List<Termo> termosExplicados
) {

    public record Impacto(
            @Description("Área afetada, por exemplo: Economia, Educação, Saúde, Trabalho, Meio ambiente, Segurança")
            @JsonProperty(required = true)
            String area,
            @Description("Descrição curta do impacto provável")
            @JsonProperty(required = true)
            String descricao,
            @Description("Certeza do impacto com base apenas no texto: BAIXA, MEDIA ou ALTA")
            @JsonProperty(required = true)
            Certeza certeza) {
    }

    public record Termo(@JsonProperty(required = true) String termo, @JsonProperty(required = true) String explicacao) {
    }
}
