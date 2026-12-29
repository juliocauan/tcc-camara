package br.tcc.camara.dominio.servico.externo.camara;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class LeitorInteiroTeor {

    @Qualifier("clienteCamara")
    private final RestClient restClient;

    public Optional<String> obterTexto(String urlInteiroTeor) {
        if (urlInteiroTeor == null || urlInteiroTeor.isBlank()) {
            return Optional.empty();
        }
        try {
            byte[] pdf = restClient.get().uri(URI.create(urlInteiroTeor)).retrieve().body(byte[].class);
            if (pdf == null || pdf.length == 0) {
                return Optional.empty();
            }
            String texto = LimpadorInteiroTeor.limpar(paginas(pdf));
            return texto.isBlank() ? Optional.empty() : Optional.of(texto);
        } catch (RestClientException | IOException | IllegalArgumentException falha) {
            log.warn("Não foi possível ler o inteiro teor em {}: {}", urlInteiroTeor, falha.getMessage());
            return Optional.empty();
        }
    }

    private static List<String> paginas(byte[] pdf) throws IOException {
        try (PDDocument documento = Loader.loadPDF(pdf)) {
            PDFTextStripper extrator = new PDFTextStripper();
            extrator.setSortByPosition(true);
            List<String> paginas = new ArrayList<>();
            for (int pagina = 1; pagina <= documento.getNumberOfPages(); pagina++) {
                extrator.setStartPage(pagina);
                extrator.setEndPage(pagina);
                paginas.add(extrator.getText(documento));
            }
            return paginas;
        }
    }
}
