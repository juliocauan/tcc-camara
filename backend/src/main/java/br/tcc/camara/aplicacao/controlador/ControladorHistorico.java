package br.tcc.camara.aplicacao.controlador;

import br.tcc.camara.aplicacao.dto.ItemHistoricoDto;
import br.tcc.camara.dominio.servico.ServicoHistorico;
import br.tcc.camara.util.mapeador.MapeadorProposicao;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/proposicoes/historico")
public class ControladorHistorico {

    private final ServicoHistorico servicoHistorico;

    @GetMapping
    public List<ItemHistoricoDto> listar() {
        return MapeadorProposicao.INSTANCIA.paraItensHistorico(servicoHistorico.listarRecentes());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void limpar() {
        servicoHistorico.limpar();
    }
}
