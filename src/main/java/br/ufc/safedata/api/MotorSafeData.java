package br.ufc.safedata.api;

import br.ufc.safedata.core.OcorrenciaTexto;
import br.ufc.safedata.estrategias.EstrategiaMascaramento;
import br.ufc.safedata.estrategias.EstrategiaProtecao;
import br.ufc.safedata.estrategias.EstrategiaRemocao;
import br.ufc.safedata.reconhecedores.ReconhecedorContato;
import br.ufc.safedata.reconhecedores.ReconhecedorCPF;
import br.ufc.safedata.reconhecedores.ReconhecedorEmail;
import br.ufc.safedata.reconhecedores.ReconhecedorPII;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MotorSafeData {
    private final List<ReconhecedorPII> reconhecedores = new ArrayList<>();
    private final ConfiguracaoSafeData configuracao;

    public MotorSafeData() {
        this(configuracaoPadrao());
    }

    public MotorSafeData(ConfiguracaoSafeData configuracao) {
        this.configuracao = configuracao;
        registrarReconhecedor(new ReconhecedorCPF());
        registrarReconhecedor(new ReconhecedorEmail());
        registrarReconhecedor(new ReconhecedorContato());
    }

    private static ConfiguracaoSafeData configuracaoPadrao() {
        ConfiguracaoSafeData padrao = new ConfiguracaoSafeData();
        padrao.definirEstrategiaPorTipo("CPF", new EstrategiaMascaramento());
        padrao.definirEstrategiaPorTipo("EMAIL", new EstrategiaRemocao());
        padrao.definirEstrategiaPorTipo("TELEFONE", new EstrategiaMascaramento());
        return padrao;
    }

    public void registrarReconhecedor(ReconhecedorPII reconhecedor) {
        this.reconhecedores.add(reconhecedor);
    }

    public List<OcorrenciaTexto> analisar(String texto) {
        return analisar(texto, this.configuracao);
    }

    public String proteger(String texto) {
        return proteger(texto, this.configuracao);
    }

    public String proteger(String texto, ConfiguracaoSafeData configPersonalizada) {
        List<OcorrenciaTexto> ocorrencias = analisar(texto, configPersonalizada);
        if (ocorrencias.isEmpty()) {
            return texto;
        }

        configPersonalizada.reiniciarEstrategias();

        List<String> substituicoes = new ArrayList<>();
        for (OcorrenciaTexto oc : ocorrencias) {
            EstrategiaProtecao estrategia = configPersonalizada.obterEstrategiaPara(oc.getTipoDado());
            substituicoes.add(estrategia.aplicar(texto, oc));
        }

        StringBuilder resultado = new StringBuilder(texto);
        for (int i = ocorrencias.size() - 1; i >= 0; i--) {
            OcorrenciaTexto oc = ocorrencias.get(i);
            resultado.replace(oc.getInicio(), oc.getFim(), substituicoes.get(i));
        }

        return resultado.toString();
    }

    private List<OcorrenciaTexto> analisar(String texto, ConfiguracaoSafeData config) {
        if (texto == null || texto.isEmpty()) {
            return Collections.emptyList();
        }

        List<OcorrenciaTexto> candidatas = new ArrayList<>();
        for (ReconhecedorPII reconhecedor : reconhecedores) {
            if (!config.isTipoAtivo(reconhecedor.getTipoSuportado())) {
                continue;
            }
            for (OcorrenciaTexto oc : reconhecedor.buscarOcorrencias(texto)) {
                if (oc.getConfianca() >= config.getLimiarConfianca()) {
                    candidatas.add(oc);
                }
            }
        }

        candidatas.sort(Comparator.comparingInt(OcorrenciaTexto::getInicio)
                .thenComparing(Comparator.comparingDouble(OcorrenciaTexto::getConfianca).reversed()));

        List<OcorrenciaTexto> resultado = new ArrayList<>();
        int ultimoFim = -1;
        for (OcorrenciaTexto oc : candidatas) {
            if (oc.getInicio() >= ultimoFim) {
                resultado.add(oc);
                ultimoFim = oc.getFim();
            }
        }
        return resultado;
    }
}
