package br.ufc.safedata.estrategias;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.HashMap;
import java.util.Map;

public class EstrategiaSubstituicao implements EstrategiaProtecao {
    private final Map<String, Integer> contadoresPorTipo = new HashMap<>();

    @Override
    public String aplicar(String textoOriginal, OcorrenciaTexto ocorrencia) {
        String tipo = ocorrencia.getTipoDado();
        int sequencial = contadoresPorTipo.getOrDefault(tipo, 0) + 1;
        contadoresPorTipo.put(tipo, sequencial);
        return "[" + tipo + "_" + sequencial + "]";
    }

    @Override
    public void iniciarTexto() {
        contadoresPorTipo.clear();
    }
}
