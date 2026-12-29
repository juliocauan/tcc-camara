package br.tcc.camara.infraestrutura.excecao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class TratadorErros {

    @ExceptionHandler(ProposicaoNaoEncontradaException.class)
    ProblemDetail naoEncontrada(ProposicaoNaoEncontradaException excecao) {
        return problema(HttpStatus.NOT_FOUND, "proposicao-nao-encontrada", "Proposição não encontrada.");
    }

    @ExceptionHandler(FonteIndisponivelException.class)
    ProblemDetail fonteIndisponivel(FonteIndisponivelException excecao) {
        log.warn("API indisponível", excecao);
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "fonte-indisponivel",
            "Não foi possível falar com a API e esta consulta ainda não está salva no computador.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail requisicaoInvalida(IllegalArgumentException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "requisicao-invalida", excecao.getMessage());
    }

    @ExceptionHandler(ChaveIaAusenteException.class)
    ProblemDetail chaveAusente(ChaveIaAusenteException excecao) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "ia-chave-ausente",
            "Para gerar resumos, o aplicativo usa a IA Jurema, que precisa de uma chave de acesso. Crie a chave "
                + "em jurema.ai (Configurações → Chaves de API), coloque-a na variável de ambiente "
                + "TCC_CAMARA_JUREMA_CHAVE e abra o aplicativo de novo.");
    }

    @ExceptionHandler(ChaveIaInvalidaException.class)
    ProblemDetail chaveInvalida(ChaveIaInvalidaException excecao) {
        log.warn("A IA recusou a chave de acesso", excecao);
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "ia-chave-invalida",
            "A IA Jurema recusou a chave de acesso. Confira o valor de TCC_CAMARA_JUREMA_CHAVE e abra o "
                + "aplicativo de novo.");
    }

    @ExceptionHandler(IaIndisponivelException.class)
    ProblemDetail iaIndisponivel(IaIndisponivelException excecao) {
        log.warn("Modelo de linguagem indisponível", excecao);
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "ia-indisponivel",
            "O serviço de IA Jurema não respondeu. Confira a conexão com a internet e tente novamente.");
    }

    @ExceptionHandler(FalhaGeracaoResumoException.class)
    ProblemDetail falhaGeracao(FalhaGeracaoResumoException excecao) {
        log.warn("O modelo de linguagem devolveu um resumo inválido", excecao);
        return problema(HttpStatus.BAD_GATEWAY, "falha-geracao-resumo",
            "A IA não conseguiu gerar um resumo válido desta vez. Tente novamente.");
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
