package br.ufc.safedata.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufc.safedata.core.OcorrenciaTexto;
import br.ufc.safedata.estrategias.EstrategiaSubstituicao;
import br.ufc.safedata.reconhecedores.ReconhecedorCartaoCredito;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MotorSafeDataTest {

    private MotorSafeData motor;

    @BeforeEach
    void setUp() {
        motor = new MotorSafeData();
    }

    @Test
    @DisplayName("Deve identificar CPF válido e mascarar mantendo pontuação")
    void deveProtegerCpfValido() {
        String resultado = motor.proteger("Meu CPF é 529.982.247-25 registrado.");

        assertTrue(resultado.contains("***.982.247-**"));
        assertFalse(resultado.contains("529.982.247-25"));
    }

    @Test
    @DisplayName("Deve ignorar CPF com dígitos verificadores inválidos")
    void deveIgnorarCpfInvalido() {
        List<OcorrenciaTexto> ocorrencias = motor.analisar("CPF falso: 111.111.111-11 e 123.456.789-00.");

        assertTrue(ocorrencias.isEmpty());
    }

    @Test
    @DisplayName("Deve remover e-mail conforme estratégia padrão")
    void deveRemoverEmail() {
        String resultado = motor.proteger("Contato: teste@dominio.com.");

        assertTrue(resultado.contains("[EMAIL_REMOVIDO]"));
        assertFalse(resultado.contains("teste@dominio.com"));
    }

    @Test
    @DisplayName("Deve mascarar telefone preservando DDD e últimos quatro dígitos")
    void deveMascararTelefone() {
        String resultado = motor.proteger("Ligue para (85) 98888-7777 hoje.");

        assertEquals("Ligue para (85) *****-7777 hoje.", resultado);
    }

    @Test
    @DisplayName("Deve numerar substituições na ordem de aparição e reiniciar a cada texto")
    void deveSubstituirSequencialmente() {
        ConfiguracaoSafeData config = new ConfiguracaoSafeData();
        config.definirEstrategiaPorTipo("TELEFONE", new EstrategiaSubstituicao());
        MotorSafeData motorSubstituicao = new MotorSafeData(config);

        String texto = "A: (85) 98888-7777 e B: (85) 97777-6666.";

        assertEquals("A: [TELEFONE_1] e B: [TELEFONE_2].", motorSubstituicao.proteger(texto));
        assertEquals("A: [TELEFONE_1] e B: [TELEFONE_2].", motorSubstituicao.proteger(texto));
    }

    @Test
    @DisplayName("Deve permitir registrar o reconhecedor de Cartão de Crédito sem alterar o código base")
    void devePermitirExtensaoComCartaoCredito() {
        motor.registrarReconhecedor(new ReconhecedorCartaoCredito());

        String texto = "Pagamento aprovado no cartão 4532 0151 1283 0366 do cliente.";
        List<OcorrenciaTexto> ocorrencias = motor.analisar(texto);

        assertEquals(1, ocorrencias.size());
        assertEquals("CARTAO_CREDITO", ocorrencias.get(0).getTipoDado());

        String resultado = motor.proteger(texto);

        assertTrue(resultado.contains("**** **** **** ****"));
        assertFalse(resultado.contains("4532 0151 1283 0366"));
    }

    @Test
    @DisplayName("Deve carregar estratégias e tipos ativos do arquivo YAML")
    void deveCarregarConfiguracaoYaml() throws IOException {
        String yaml = "safedata:\n"
                + "  limiar_confianca: 0.70\n"
                + "  tipos_pii_ativos:\n"
                + "    - CPF\n"
                + "    - EMAIL\n"
                + "  estrategias_padrao:\n"
                + "    CPF: SUBSTITUIR\n"
                + "    EMAIL: REMOVER\n";

        ConfiguracaoSafeData config = ConfiguracaoSafeData.carregar(
                new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8)));
        MotorSafeData motorYaml = new MotorSafeData(config);

        String resultado = motorYaml.proteger("CPF 529.982.247-25, a@b.com, tel (85) 98888-7777.");

        assertEquals("CPF [CPF_1], [EMAIL_REMOVIDO], tel (85) 98888-7777.", resultado);
    }
}
