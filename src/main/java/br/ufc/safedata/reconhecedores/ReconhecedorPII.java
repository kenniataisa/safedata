package br.ufc.safedata.reconhecedores;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.List;

public interface ReconhecedorPII {
    String getTipoSuportado();

    List<OcorrenciaTexto> buscarOcorrencias(String texto);
}
