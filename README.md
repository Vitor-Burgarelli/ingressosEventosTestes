# Plataforma de Eventos e Venda de Ingressos

Núcleo de domínio e suíte de testes unitários de uma plataforma de eventos e venda de ingressos desenvolvida em **Java 17 + Maven + JUnit 5 + JaCoCo**, focada em **modelagem orientada a objetos, padrões de projeto (GoF) e testabilidade determinística de regras de negócio**.

> Projeto de Engenharia de Software (UDESC) — Karla Bertol e Vitor Cardoso Burgarelli.

## O problema resolvido

Sistemas de venda de ingressos concentram regras críticas de estado, prazo e precificação: reservas que expiram e precisam devolver vagas ao lote, faixas de reembolso dependentes da antecedência do evento, diferentes políticas de preço por categoria e validação rigorosa na portaria (evitando check-in duplicado, de outro evento ou de ingresso cancelado/expirado).

O domínio resolve essas regras sem acoplamento a frameworks externos, combinando:

1. **Padrão Strategy (Preços e Reembolsos):** encapsula cálculos variáveis em políticas intercambiáveis — `PoliticaPreco` (`PrecoInteira`, `PrecoMeia`, `PrecoVip`) e `PoliticaReembolso` (`Reembolso100`, `Reembolso50`, `SemReembolso`).
2. **Padrão State (Ciclo de Vida do Ingresso):** controla todas as transições válidas entre `IngressoReservado`, `IngressoPago`, `IngressoUtilizado`, `IngressoCancelado` e `IngressoExpirado`, bloqueando operações ilegais diretamente no estado atual.
3. **Padrão Factory (Criação e Seleção de Políticas):** centraliza geração de código único e precificação em `IngressoFactory` e a seleção da faixa de reembolso por antecedência em `PoliticaReembolsoFactory`.
4. **Injeção de Dependências para Testabilidade:** abstrações de `Relogio`, `OperadoraPagamento` e `IngressoRepositorio` permitem testar expiração de reservas (10 min) e janelas de reembolso (7 dias / 48 h) de forma 100% determinística sem `Thread.sleep`.

## Stack

- **Linguagem e Build:** Java 17 + Maven
- **Testes e Cobertura:** JUnit 5 (`5.10.1`) + Maven Surefire + JaCoCo (`0.8.11`)

## Arquitetura

```text
ingressos/
├── pom.xml                                        # Configuração Maven, JUnit 5 e JaCoCo
└── src/
    ├── main/java/ingressos/
    │   ├── Evento.java, Lote.java, Pedido.java    # Agregados e regras de capacidade/período
    │   ├── Ingresso.java, TipoIngresso.java       # Entidades de ingresso e categorias
    │   ├── PoliticaPreco*.java / Preco*.java      # Strategy de precificação
    │   ├── PoliticaReembolso*.java / Reembolso*   # Strategy + Factory de reembolso
    │   ├── EstadoIngresso.java / Ingresso*.java   # State do ciclo de vida do ingresso
    │   ├── IngressoFactory.java                   # Factory de emissão com código único
    │   ├── VendaService.java, PortariaService.java# Serviços de compra, pagamento e check-in
    │   └── Relogio*, OperadoraPagamento*, *Repo*  # Portas e implementações em memória/simuladas
    └── test/java/ingressos/
        └── PlataformaIngressosTest.java           # Suíte com 41 testes unitários (US01–US10)
```

## Padrões de projeto e regras de negócio

| Padrão | Classes | Regra aplicada |
|---|---|---|
| **Strategy** | `PoliticaPreco` (`PrecoInteira`, `PrecoMeia`, `PrecoVip`) | Inteira = 100%, Meia = 50%, VIP = +30% (configurável) |
| **Strategy** | `PoliticaReembolso` (`Reembolso100`, `Reembolso50`, `SemReembolso`) | `> 7 dias` = 100%; `48 h` a `7 dias` (inclusive) = 50%; `< 48 h` = 0% |
| **State** | `EstadoIngresso` (`Reservado`, `Pago`, `Utilizado`, `Cancelado`, `Expirado`) | Valida transições de pagamento, expiração, cancelamento e check-in |
| **Factory** | `IngressoFactory`, `PoliticaReembolsoFactory` | Emissão com código único e escolha automática da política de reembolso |

### Regras centrais implementadas
- **Lotes e capacidade:** a soma dos lotes não pode exceder a capacidade do evento e o fim de venda deve ser anterior ao início do evento.
- **Reservas com prazo:** `VendaService` reserva vagas no lote com prazo padrão de **10 minutos**; pagamento recusado ou expirado devolve automaticamente as vagas ao lote.
- **Contagem de vendidos:** contabiliza apenas ingressos `PAGO` e `UTILIZADO` (reservas pendentes, expiradas e canceladas não entram).
- **Portaria:** `PortariaService` valida código existente, status `PAGO` e correspondência do `eventoId`, bloqueando reentrada.

## Como executar testes e cobertura

Requisitos: **JDK 17+** e **Maven**.

```bash
# Executa os 41 testes unitários (JUnit 5)
mvn test

# Executa os testes e gera o relatório HTML de cobertura (JaCoCo)
mvn verify
```

Após `mvn verify`, abra o relatório de cobertura em:
```text
target/site/jacoco/index.html
```

## Cobertura de testes (`PlataformaIngressosTest.java`)

A suíte possui **41 testes** organizados por história de usuário (`US01` a `US10`), com foco em **valores-limite** e **transições inválidas**:

| Histórias | Cenários cobertos |
|---|---|
| **US01 / US02** | Validação de evento (capacidade, data, local), limites de capacidade dos lotes e fronteiras exatas do período de venda |
| **US03 / US05** | Cálculo de preço por categoria (`INTEIRA`, `MEIA_ENTRADA`, `VIP`) |
| **US04** | Contagem de ingressos vendidos e restantes (pagos vs. pendentes vs. cancelados) |
| **US06 / US07** | Reserva de vagas, compra multi-tipo, limite exato do lote (`n` vs `n + 1`), pagamento aprovado/recusado, limite exato de 10 min e expiração de reservas |
| **US08** | Reembolso nas fronteiras exatas (`> 7 dias`, `7 dias`, `48 h`, `< 48 h`), devolução de vaga e bloqueio de cancelamento em estados inválidos |
| **US09 / US10** | Check-in válido, bloqueio de check-in duplicado/outro evento/não pago/cancelado/expirado, consulta por código e comprovante do pedido |

## Limitações conhecidas e trade-offs

- **Persistência em memória:** `IngressoRepositorioMemoria` armazena os dados em memória; a interface `IngressoRepositorio` já desacopla o domínio para plugar banco relacional futuramente.
- **Gateway de pagamento simulado:** `PagamentoSimulado` implementa `OperadoraPagamento` para testes determinísticos de aprovação e recusa.
- **Foco no núcleo de domínio:** não inclui camada HTTP/REST nem interface gráfica, priorizando modelagem limpa, padrões de projeto e cobertura de testes unitários.
- **Execução single-thread:** controle de concorrência em banco de dados / múltiplas requisições simultâneas está fora do escopo deste módulo.
