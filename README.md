# SafeData

Biblioteca em Java para projetado para identificar e sanitizar informações pessoais identificáveis em textos brutos. O objetivo principal do projeto é oferecer um ativo modular e extensível, que qualquer aplicação da empresa possa importar e utilizar sem complicações de
infraestrutura.

## Requisitos

- Java 17 ou superior
- Maven 3.8 ou superior

## Como compilar, testar e executar

```bash
mvn clean package
mvn test
java -cp target/classes br.ufc.safedata.Main
```

A classe `Main` executa quatro demonstrações: uso padrão, estratégias personalizadas, reconhecedor estendido (cartão de crédito) e configuração externa via YAML.

## Como usar em outro projeto

Instale a biblioteca no repositório Maven local:

```bash
mvn install
```

Adicione a dependência no `pom.xml` do projeto consumidor:

```xml
<dependency>
    <groupId>br.ufc.safedata</groupId>
    <artifactId>safedata</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Uso simples

```java
MotorSafeData safeData = new MotorSafeData();
String sanitizado = safeData.proteger("CPF 529.982.247-25, e-mail carlos@email.com, tel (85) 98888-7777.");
```

Saída:

```
CPF ***.982.247-**, e-mail [EMAIL_REMOVIDO], tel (85) *****-7777.
```

O CPF é validado pelos dígitos verificadores, então use CPFs válidos nos testes.

## Modos de proteção

| Estratégia | Classe | Exemplo de saída |
| --- | --- | --- |
| Mascaramento | `EstrategiaMascaramento` | `***.982.247-**` |
| Remoção | `EstrategiaRemocao` | `[EMAIL_REMOVIDO]` |
| Substituição | `EstrategiaSubstituicao` | `[TELEFONE_1]` |

## Extensibilidade

Para suportar um novo tipo de dado, implemente `ReconhecedorPII` e registre no motor:

```java
MotorSafeData safeData = new MotorSafeData();
safeData.registrarReconhecedor(new ReconhecedorCartaoCredito());
```

Para trocar a estratégia de um tipo:

```java
ConfiguracaoSafeData config = new ConfiguracaoSafeData();
config.definirEstrategiaPorTipo("EMAIL", new EstrategiaMascaramento());
MotorSafeData safeData = new MotorSafeData(config);
```

## Configuração externa

```yaml
safedata:
  limiar_confianca: 0.70
  tipos_pii_ativos:
    - CPF
    - EMAIL
    - TELEFONE
  estrategias_padrao:
    CPF: MASCARAR
    EMAIL: REMOVER
    TELEFONE: SUBSTITUIR
```

```java
ConfiguracaoSafeData config = ConfiguracaoSafeData.carregar(Path.of("configuracao-safedata.yml"));
MotorSafeData safeData = new MotorSafeData(config);
```

Estratégias aceitas: `MASCARAR`, `REMOVER` e `SUBSTITUIR`. Tipos fora de `tipos_pii_ativos` são ignorados.

## Estrutura

```
src/main/java/br/ufc/safedata/
├── core/            modelos imutáveis (OcorrenciaTexto)
├── reconhecedores/  contrato ReconhecedorPII e implementações
├── estrategias/     Mascaramento, Remoção e Substituição
└── api/             MotorSafeData e ConfiguracaoSafeData
src/main/resources/configuracao-safedata.yml
src/test/java/br/ufc/safedata/api/MotorSafeDataTest.java
```

## Padrões aplicados

- Facade: `MotorSafeData`
- Strategy: `EstrategiaProtecao`
- Pipeline de reconhecedores: lista de `ReconhecedorPII`
- Variabilidade por extensão (novos reconhecedores) e por configuração (YAML)
