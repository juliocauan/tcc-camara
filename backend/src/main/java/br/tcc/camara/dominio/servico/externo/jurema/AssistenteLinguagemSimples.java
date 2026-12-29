package br.tcc.camara.dominio.servico.externo.jurema;

import br.tcc.camara.dominio.servico.externo.jurema.dto.RespostaResumoDto;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

interface AssistenteLinguagemSimples {

    @SystemMessage(fromResource = "prompts/resumo-sistema.txt")
    @UserMessage(fromResource = "prompts/resumo-usuario.txt")
    RespostaResumoDto resumir(@V("referencia") String referencia,
                              @V("ementa") String ementa,
                              @V("ementaDetalhada") String ementaDetalhada,
                              @V("palavrasChave") String palavrasChave,
                              @V("inteiroTeor") String inteiroTeor);
}
