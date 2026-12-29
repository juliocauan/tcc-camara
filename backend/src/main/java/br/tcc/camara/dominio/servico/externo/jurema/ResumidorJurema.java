package br.tcc.camara.dominio.servico.externo.jurema;

import br.tcc.camara.dominio.modelo.Proposicao;
import br.tcc.camara.dominio.modelo.ResumoLinguagemSimples;
import br.tcc.camara.dominio.servico.externo.jurema.dto.RespostaResumoDto;
import br.tcc.camara.infraestrutura.configuracao.PropriedadesIa;
import br.tcc.camara.infraestrutura.excecao.ChaveIaAusenteException;
import br.tcc.camara.infraestrutura.excecao.ChaveIaInvalidaException;
import br.tcc.camara.infraestrutura.excecao.FalhaGeracaoResumoException;
import br.tcc.camara.infraestrutura.excecao.IaIndisponivelException;
import br.tcc.camara.util.mapeador.MapeadorRespostaResumo;
import dev.langchain4j.exception.AuthenticationException;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.output.OutputParsingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ResumidorJurema {

    private static final int MAXIMO_TENTATIVAS = 2;
    private static final int CARACTERES_POR_TOKEN = 3;
    private static final int TOKENS_ALEM_DO_TEXTO = 2048;

    private final AssistenteLinguagemSimples assistente;
    private final PropriedadesIa propriedades;

    public ResumidorJurema(ChatModel modelo, PropriedadesIa propriedades) {
        this.assistente = AiServices.create(AssistenteLinguagemSimples.class, modelo);
        this.propriedades = propriedades;
    }

    public ResumoLinguagemSimples resumir(Proposicao proposicao, String inteiroTeor) {
        if (propriedades.chave() == null || propriedades.chave().isBlank()) {
            throw new ChaveIaAusenteException();
        }
        RuntimeException ultimaFalha = null;
        for (int tentativa = 1; tentativa <= MAXIMO_TENTATIVAS; tentativa++) {
            RespostaResumoDto resposta = perguntar(proposicao, inteiroTeor);
            try {
                return MapeadorRespostaResumo.paraEntidade(proposicao.getId(), resposta);
            } catch (RuntimeException invalida) {
                ultimaFalha = invalida;
            }
        }
        throw new FalhaGeracaoResumoException("O modelo de linguagem devolveu um resumo incompleto", ultimaFalha);
    }

    private RespostaResumoDto perguntar(Proposicao proposicao, String inteiroTeor) {
        String inteiroTeorCabivel = cabivelNoContexto(proposicao, inteiroTeor);
        try {
            return assistente.resumir(
                proposicao.getReferencia(),
                proposicao.getEmenta(),
                textoOu(proposicao.getEmentaDetalhada(), "(não informada)"),
                textoOu(proposicao.getPalavrasChave(), "(não informadas)"),
                textoOu(inteiroTeorCabivel, "(não disponível)"));
        } catch (OutputParsingException ilegivel) {
            return null;
        } catch (AuthenticationException recusada) {
            throw new ChaveIaInvalidaException(recusada);
        } catch (RuntimeException falha) {
            throw new IaIndisponivelException("O modelo de linguagem falhou: " + falha.getMessage(), falha);
        }
    }

    //TODO ainda cabe?
    private String cabivelNoContexto(Proposicao proposicao, String inteiroTeor) {
        int maximoCaracteres = (propriedades.contextoMaximo() - TOKENS_ALEM_DO_TEXTO) * CARACTERES_POR_TOKEN
            - caracteresSemInteiroTeor(proposicao);
        if (inteiroTeor.length() <= maximoCaracteres) {
            return inteiroTeor;
        }
        log.warn("O inteiro teor de {} tem {} caracteres e foi cortado em {} para caber no contexto do modelo",
            proposicao.getReferencia(), inteiroTeor.length(), maximoCaracteres);
        return inteiroTeor.substring(0, Math.max(0, maximoCaracteres));
    }

    private static int caracteresSemInteiroTeor(Proposicao proposicao) {
        return proposicao.getReferencia().length() + proposicao.getEmenta().length()
            + proposicao.getEmentaDetalhada().length() + proposicao.getPalavrasChave().length();
    }

    private static String textoOu(String texto, String substituto) {
        return texto == null || texto.isEmpty() ? substituto : texto;
    }
}
