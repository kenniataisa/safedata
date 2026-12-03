package br.ufc.safedata.estrategias;

import br.ufc.safedata.core.OcorrenciaTexto;

public class EstrategiaMascaramento implements EstrategiaProtecao {
    private final char caractereMascara;

    public EstrategiaMascaramento() {
        this('*');
    }

    public EstrategiaMascaramento(char caractereMascara) {
        this.caractereMascara = caractereMascara;
    }

    @Override
    public String aplicar(String textoOriginal, OcorrenciaTexto ocorrencia) {
        String trecho = textoOriginal.substring(ocorrencia.getInicio(), ocorrencia.getFim());
        int totalDigitos = contarDigitos(trecho);
        StringBuilder mascarado = new StringBuilder();
        int indiceDigito = 0;

        for (char c : trecho.toCharArray()) {
            if (Character.isDigit(c)) {
                boolean mascarar = deveMascararDigito(ocorrencia.getTipoDado(), indiceDigito, totalDigitos);
                mascarado.append(mascarar ? caractereMascara : c);
                indiceDigito++;
            } else if (Character.isLetter(c)) {
                mascarado.append(caractereMascara);
            } else {
                mascarado.append(c);
            }
        }
        return mascarado.toString();
    }

    private boolean deveMascararDigito(String tipo, int indice, int total) {
        switch (tipo) {
            case "CPF":
                return indice < 3 || indice >= total - 2;
            case "TELEFONE":
                return indice >= 2 && indice < total - 4;
            default:
                return true;
        }
    }

    private int contarDigitos(String trecho) {
        int total = 0;
        for (char c : trecho.toCharArray()) {
            if (Character.isDigit(c)) {
                total++;
            }
        }
        return total;
    }
}
