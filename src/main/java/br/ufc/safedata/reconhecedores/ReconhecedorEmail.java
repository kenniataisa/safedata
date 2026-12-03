package br.ufc.safedata.reconhecedores;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReconhecedorEmail implements ReconhecedorPII {
    private static final Pattern PADRAO_EMAIL = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b"
    );

    @Override
    public String getTipoSuportado() {
        return "EMAIL";
    }

    @Override
    public List<OcorrenciaTexto> buscarOcorrencias(String texto) {
        List<OcorrenciaTexto> ocorrencias = new ArrayList<>();
        Matcher matcher = PADRAO_EMAIL.matcher(texto);

        while (matcher.find()) {
            ocorrencias.add(new OcorrenciaTexto(matcher.start(), matcher.end(), getTipoSuportado(), 0.95f));
        }
        return ocorrencias;
    }
}
