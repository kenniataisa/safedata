package br.ufc.safedata;

import br.ufc.safedata.api.ConfiguracaoSafeData;
import br.ufc.safedata.api.MotorSafeData;
import br.ufc.safedata.estrategias.EstrategiaMascaramento;
import br.ufc.safedata.estrategias.EstrategiaRemocao;
import br.ufc.safedata.estrategias.EstrategiaSubstituicao;
import br.ufc.safedata.reconhecedores.ReconhecedorCartaoCredito;
import java.io.InputStream;

public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("=== SAFEDATA ===\n");

        String textoBruto = "O cliente Kennia Taisa, CPF 529.982.247-25, "
                + "entrou em contato pelo e-mail carlos.silva@email.com, "
                + "contato (85) 98888-7777 e Cartão: 4532 0151 1283 0366.";

        MotorSafeData motorPadrao = new MotorSafeData();

        System.out.println("1. Sanitização Padrão:");
        System.out.println("Entrada: " + textoBruto);
        System.out.println("Saída  : " + motorPadrao.proteger(textoBruto) + "\n");

        ConfiguracaoSafeData configCustom = new ConfiguracaoSafeData();
        configCustom.definirEstrategiaPorTipo("CPF", new EstrategiaSubstituicao());
        configCustom.definirEstrategiaPorTipo("EMAIL", new EstrategiaMascaramento());
        configCustom.definirEstrategiaPorTipo("TELEFONE", new EstrategiaRemocao());

        MotorSafeData motorCustom = new MotorSafeData(configCustom);

        System.out.println("2. Sanitização com Estratégias Personalizadas:");
        System.out.println("Saída  : " + motorCustom.proteger(textoBruto) + "\n");

        motorPadrao.registrarReconhecedor(new ReconhecedorCartaoCredito());

        System.out.println("3. Sanitização com Reconhecedor Estendido (Cartão de Crédito):");
        System.out.println("Saída  : " + motorPadrao.proteger(textoBruto) + "\n");

        try (InputStream yml = Main.class.getResourceAsStream("/configuracao-safedata.yml")) {
            MotorSafeData motorYaml = new MotorSafeData(ConfiguracaoSafeData.carregar(yml));
            motorYaml.registrarReconhecedor(new ReconhecedorCartaoCredito());

            System.out.println("4. Sanitização com Configuração Externa (configuracao-safedata.yml):");
            System.out.println("Saída  : " + motorYaml.proteger(textoBruto));
        }

        System.out.println("\n============================================");
    }
}
