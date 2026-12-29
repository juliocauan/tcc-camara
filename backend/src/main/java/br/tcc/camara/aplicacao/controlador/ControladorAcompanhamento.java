package br.tcc.camara.aplicacao.controlador;

import br.tcc.camara.aplicacao.dto.ItemAcompanhadaDto;
import br.tcc.camara.dominio.servico.ServicoAcompanhamento;
import br.tcc.camara.util.mapeador.MapeadorProposicao;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/proposicoes")
public class ControladorAcompanhamento {

    private final ServicoAcompanhamento servicoAcompanhamento;

    @GetMapping("/acompanhadas")
    public List<ItemAcompanhadaDto> listar() {
        return MapeadorProposicao.INSTANCIA.paraItensAcompanhadas(servicoAcompanhamento.listar());
    }

    @PutMapping("/{id}/acompanhamento")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void acompanhar(@PathVariable long id) {
        servicoAcompanhamento.acompanhar(id);
    }

    @DeleteMapping("/{id}/acompanhamento")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deixarDeAcompanhar(@PathVariable long id) {
        servicoAcompanhamento.deixarDeAcompanhar(id);
    }
}
