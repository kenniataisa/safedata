package br.ufc.safedata.api;

import br.ufc.safedata.estrategias.EstrategiaMascaramento;
import br.ufc.safedata.estrategias.EstrategiaProtecao;
import br.ufc.safedata.estrategias.EstrategiaRemocao;
import br.ufc.safedata.estrategias.EstrategiaSubstituicao;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ConfiguracaoSafeData {
    private float limiarConfianca = 0.70f;
    private EstrategiaProtecao estrategiaPadrao = new EstrategiaMascaramento();
    private final Map<String, EstrategiaProtecao> estrategiasPorTipo = new HashMap<>();
    private final Set<String> tiposAtivos = new LinkedHashSet<>();

    public float getLimiarConfianca() {
        return limiarConfianca;
    }

    public void setLimiarConfianca(float limiarConfianca) {
        this.limiarConfianca = limiarConfianca;
    }

    public EstrategiaProtecao getEstrategiaPadrao() {
        return estrategiaPadrao;
    }

    public void setEstrategiaPadrao(EstrategiaProtecao estrategiaPadrao) {
        this.estrategiaPadrao = estrategiaPadrao;
    }

    public void definirEstrategiaPorTipo(String tipoPII, EstrategiaProtecao estrategia) {
        this.estrategiasPorTipo.put(tipoPII, estrategia);
    }

    public EstrategiaProtecao obterEstrategiaPara(String tipoPII) {
        return estrategiasPorTipo.getOrDefault(tipoPII, estrategiaPadrao);
    }

    public void definirTiposAtivos(Set<String> tipos) {
        this.tiposAtivos.clear();
        this.tiposAtivos.addAll(tipos);
    }

    public boolean isTipoAtivo(String tipoPII) {
        return tiposAtivos.isEmpty() || tiposAtivos.contains(tipoPII);
    }

    public void reiniciarEstrategias() {
        estrategiaPadrao.iniciarTexto();
        for (EstrategiaProtecao estrategia : estrategiasPorTipo.values()) {
            estrategia.iniciarTexto();
        }
    }

    public static ConfiguracaoSafeData carregar(Path arquivo) throws IOException {
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            return carregar(entrada);
        }
    }

    public static ConfiguracaoSafeData carregar(InputStream entrada) throws IOException {
        ConfiguracaoSafeData configuracao = new ConfiguracaoSafeData();
        Set<String> tipos = new LinkedHashSet<>();
        String secao = "";

        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String texto = linha.strip();
                if (texto.isEmpty() || texto.startsWith("#") || texto.equals("safedata:")) {
                    continue;
                }
                if (texto.startsWith("- ")) {
                    if (secao.equals("tipos_pii_ativos")) {
                        tipos.add(texto.substring(2).strip().toUpperCase());
                    }
                    continue;
                }
                int separador = texto.indexOf(':');
                if (separador < 0) {
                    continue;
                }
                String chave = texto.substring(0, separador).strip();
                String valor = texto.substring(separador + 1).strip();

                if (valor.isEmpty()) {
                    secao = chave;
                } else if (chave.equals("limiar_confianca")) {
                    configuracao.setLimiarConfianca(Float.parseFloat(valor));
                    secao = "";
                } else if (secao.equals("estrategias_padrao")) {
                    configuracao.definirEstrategiaPorTipo(chave.toUpperCase(), criarEstrategia(valor));
                }
            }
        }

        configuracao.definirTiposAtivos(tipos);
        return configuracao;
    }

    private static EstrategiaProtecao criarEstrategia(String nome) {
        switch (nome.toUpperCase()) {
            case "MASCARAR":
                return new EstrategiaMascaramento();
            case "REMOVER":
                return new EstrategiaRemocao();
            case "SUBSTITUIR":
                return new EstrategiaSubstituicao();
            default:
                throw new IllegalArgumentException("Estrategia desconhecida: " + nome);
        }
    }
}
