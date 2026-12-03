package br.ufc.safedata.estrategias;

import br.ufc.safedata.core.OcorrenciaTexto;

public class EstrategiaRemocao implements EstrategiaProtecao {
    @Override
    public String aplicar(String textoOriginal, OcorrenciaTexto ocorrencia) {
        return "[" + ocorrencia.getTipoDado() + "_REMOVIDO]";
    }
}
