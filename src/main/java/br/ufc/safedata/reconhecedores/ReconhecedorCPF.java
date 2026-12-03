package br.ufc.safedata.reconhecedores;

import br.ufc.safedata.core.OcorrenciaTexto;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReconhecedorCPF implements ReconhecedorPII {
    private static final Pattern PADRAO_CPF = Pattern.compile("\\b\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}\\b");

    @Override
    public String getTipoSuportado() {
        return "CPF";
    }

    @Override
    public List<OcorrenciaTexto> buscarOcorrencias(String texto) {
        List<OcorrenciaTexto> ocorrencias = new ArrayList<>();
        Matcher matcher = PADRAO_CPF.matcher(texto);

        while (matcher.find()) {
            if (validarDigitosCPF(matcher.group())) {
                ocorrencias.add(new OcorrenciaTexto(matcher.start(), matcher.end(), getTipoSuportado(), 1.0f));
            }
        }
        return ocorrencias;
    }

    private boolean validarDigitosCPF(String cpfFormatado) {
        String numeros = cpfFormatado.replaceAll("\\D", "");
        if (numeros.length() != 11 || numeros.matches("(\\d)\\1{10}")) {
            return false;
        }

        int primeiro = calcularDigito(numeros, 9);
        if (numeros.charAt(9) - '0' != primeiro) {
            return false;
        }

        int segundo = calcularDigito(numeros, 10);
        return numeros.charAt(10) - '0' == segundo;
    }

    private int calcularDigito(String numeros, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (numeros.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int digito = 11 - (soma % 11);
        return digito >= 10 ? 0 : digito;
    }
}
