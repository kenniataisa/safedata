package br.ufc.safedata.estrategias;

import br.ufc.safedata.core.OcorrenciaTexto;

public interface EstrategiaProtecao {
    String aplicar(String textoOriginal, OcorrenciaTexto ocorrencia);

    default void iniciarTexto() {
    }
}
