package br.ufc.safedata.reconhecedores;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReconhecedorContato implements ReconhecedorPII {
    private static final Pattern PADRAO_TELEFONE = Pattern.compile(
            "\\(?\\b\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}\\b"
    );

    @Override
    public String getTipoSuportado() {
        return "TELEFONE";
    }

    @Override
    public List<OcorrenciaTexto> buscarOcorrencias(String texto) {
        List<OcorrenciaTexto> ocorrencias = new ArrayList<>();
        Matcher matcher = PADRAO_TELEFONE.matcher(texto);

        while (matcher.find()) {
            ocorrencias.add(new OcorrenciaTexto(matcher.start(), matcher.end(), getTipoSuportado(), 0.90f));
        }
        return ocorrencias;
    }
}
