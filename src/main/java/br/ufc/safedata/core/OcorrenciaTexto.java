package br.ufc.safedata.core;

public class OcorrenciaTexto {
    private final int inicio;
    private final int fim;
    private final String tipoDado;
    private final float confianca;

    public OcorrenciaTexto(int inicio, int fim, String tipoDado, float confianca) {
        this.inicio = inicio;
        this.fim = fim;
        this.tipoDado = tipoDado;
        this.confianca = confianca;
    }

    public int getInicio() {
        return inicio;
    }

    public int getFim() {
        return fim;
    }

    public String getTipoDado() {
        return tipoDado;
    }

    public float getConfianca() {
        return confianca;
    }

    @Override
    public String toString() {
        return String.format("OcorrenciaTexto{tipo='%s', inicio=%d, fim=%d, confianca=%.2f}",
                tipoDado, inicio, fim, confianca);
    }
}
