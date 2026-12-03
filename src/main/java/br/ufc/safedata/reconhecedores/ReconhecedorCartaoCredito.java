package br.ufc.safedata.reconhecedores;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReconhecedorCartaoCredito implements ReconhecedorPII {
    private static final Pattern PADRAO_CARTAO = Pattern.compile("\\b(?:\\d[ -]*?){13,19}\\b");

    @Override
    public String getTipoSuportado() {
        return "CARTAO_CREDITO";
    }

    @Override
    public List<OcorrenciaTexto> buscarOcorrencias(String texto) {
        List<OcorrenciaTexto> ocorrencias = new ArrayList<>();
        Matcher matcher = PADRAO_CARTAO.matcher(texto);

        while (matcher.find()) {
            if (validarLuhn(matcher.group())) {
                ocorrencias.add(new OcorrenciaTexto(matcher.start(), matcher.end(), getTipoSuportado(), 0.98f));
            }
        }
        return ocorrencias;
    }

    private boolean validarLuhn(String numeroFormatado) {
        String numeros = numeroFormatado.replaceAll("\\D", "");

        if (numeros.length() < 13 || numeros.length() > 19) {
            return false;
        }

        int soma = 0;
        boolean alternar = false;

        for (int i = numeros.length() - 1; i >= 0; i--) {
            int digito = numeros.charAt(i) - '0';
            if (alternar) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            soma += digito;
            alternar = !alternar;
        }

        return soma % 10 == 0;
    }
}
