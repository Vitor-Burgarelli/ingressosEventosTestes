package ingressos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários da plataforma de eventos e ingressos.
 *
 * Método da disciplina: para cada regra, identifica-se os caminhos independentes
 * (cada if/else gera um) e cria-se um teste por caminho, com valores nas fronteiras
 * (n-1, n, n+1). Os testes estão agrupados pela história de usuário (US01 a US10).
 */
class PlataformaIngressosTest {

    static final LocalDateTime AGORA = LocalDateTime.of(2027, 1, 1, 10, 0);
    static final LocalDateTime FIM_VENDA = LocalDateTime.of(2027, 2, 1, 23, 59);
    static final LocalDateTime DATA_EVENTO = LocalDateTime.of(2027, 3, 1, 20, 0);

    /** Relógio controlável: o teste decide que horas são. */
    static class RelogioTeste implements Relogio {
        private LocalDateTime agora;

        RelogioTeste(LocalDateTime agora) { this.agora = agora; }

        void avancar(Duration d) { agora = agora.plus(d); }

        void definir(LocalDateTime novo) { agora = novo; }

        @Override
        public LocalDateTime agora() { return agora; }
    }

    RelogioTeste relogio;
    PagamentoSimulado operadora;
    VendaService vendas;
    PortariaService portaria;
    TipoIngresso inteira;
    TipoIngresso meia;
    TipoIngresso vip;
    Evento evento;   // capacidade 100
    Lote lote;       // 10 ingressos a R$ 100,00

    @BeforeEach
    void preparar() {
        relogio = new RelogioTeste(AGORA);
        operadora = new PagamentoSimulado(true);
        IngressoRepositorioMemoria repositorio = new IngressoRepositorioMemoria();
        vendas = new VendaService(operadora, relogio, repositorio, new IngressoFactory());
        portaria = new PortariaService(repositorio, relogio);
        inteira = TipoIngresso.padrao(1L, CategoriaIngresso.INTEIRA);
        meia = TipoIngresso.padrao(2L, CategoriaIngresso.MEIA_ENTRADA);
        vip = TipoIngresso.padrao(3L, CategoriaIngresso.VIP);
        evento = new Evento(1L, "Show de Rock", DATA_EVENTO, "Arena Joinville", 100, "Organizador");
        lote = new Lote(1L, new BigDecimal("100.00"), 10, AGORA.minusDays(1), FIM_VENDA);
        evento.adicionarLote(lote);
    }

    // ---------- auxiliares ----------

    /** Compara valores monetários sem depender da escala (100.0 e 100.00). */
    static void assertValor(String esperado, BigDecimal obtido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtido),
                "esperado " + esperado + " mas foi " + obtido);
    }

    Pedido comprar(TipoIngresso tipo, int quantidade) {
        Map<TipoIngresso, Integer> itens = new LinkedHashMap<>();
        itens.put(tipo, quantidade);
        return vendas.iniciarCompra(lote, itens);
    }

    /** Compra e paga um ingresso inteira; devolve o ingresso (status PAGO). */
    Ingresso ingressoPago() {
        Pedido pedido = comprar(inteira, 1);
        vendas.pagar(pedido);
        return pedido.getIngressos().get(0);
    }

    // ---------- US01: cadastrar evento (validarDados) ----------

    @Test
    void teste1_eventoValido() {
        Evento e = new Evento(2L, "Palestra", LocalDateTime.now().plusDays(30), "Auditório", 50, "Org");
        assertTrue(e.validarDados());
    }

    @Test
    void teste2_capacidadeZeroEInvalida() {
        Evento e = new Evento(2L, "Palestra", LocalDateTime.now().plusDays(30), "Auditório", 0, "Org");
        assertFalse(e.validarDados());
    }

    @Test
    void teste3_dataPassadaEInvalida() {
        Evento e = new Evento(2L, "Palestra", LocalDateTime.now().minusDays(1), "Auditório", 50, "Org");
        assertFalse(e.validarDados());
    }

    @Test
    void teste4_localEmBrancoEInvalido() {
        Evento e = new Evento(2L, "Palestra", LocalDateTime.now().plusDays(30), " ", 50, "Org");
        assertFalse(e.validarDados());
    }

    // ---------- US02: definir lotes ----------

    @Test
    void teste5_lotesAteACapacidadeDoEvento() {
        Evento e = new Evento(2L, "Festival", DATA_EVENTO, "Parque", 100, "Org");
        e.adicionarLote(new Lote(2L, new BigDecimal("50.00"), 60, AGORA, FIM_VENDA));
        e.adicionarLote(new Lote(3L, new BigDecimal("80.00"), 40, AGORA, FIM_VENDA)); // 60 + 40 = 100
        assertEquals(2, e.getLotes().size());
    }

    @Test
    void teste6_somaDosLotesExcedeACapacidade() {
        Evento e = new Evento(2L, "Festival", DATA_EVENTO, "Parque", 100, "Org");
        e.adicionarLote(new Lote(2L, new BigDecimal("50.00"), 60, AGORA, FIM_VENDA));
        Lote excedente = new Lote(3L, new BigDecimal("80.00"), 41, AGORA, FIM_VENDA); // 60 + 41 = 101
        assertThrows(RegraDeNegocioException.class, () -> e.adicionarLote(excedente));
    }

    @Test
    void teste7_loteNaoPodeTerminarNoInicioDoEvento() {
        Evento e = new Evento(2L, "Festival", DATA_EVENTO, "Parque", 100, "Org");
        Lote tardio = new Lote(2L, new BigDecimal("50.00"), 10, AGORA, DATA_EVENTO);
        assertThrows(RegraDeNegocioException.class, () -> e.adicionarLote(tardio));
    }

    @Test
    void teste8_periodoDeVendaComFronteiras() {
        assertTrue(lote.estaNoPeriodoDeVenda(lote.getInicioVenda()));
        assertTrue(lote.estaNoPeriodoDeVenda(lote.getFimVenda()));
        assertFalse(lote.estaNoPeriodoDeVenda(lote.getInicioVenda().minusSeconds(1)));
        assertFalse(lote.estaNoPeriodoDeVenda(lote.getFimVenda().plusSeconds(1)));
    }

    // ---------- US03 e US05: preço por tipo (Strategy) ----------

    @Test
    void teste9_precoPorTipoDeIngresso() {
        assertValor("100.00", lote.calcularPrecoPorTipo(inteira)); // valor integral
        assertValor("50.00", lote.calcularPrecoPorTipo(meia));     // 50%
        assertValor("130.00", lote.calcularPrecoPorTipo(vip));     // acréscimo de 30%
    }

    // ---------- US04: vendas e ocupação ----------

    @Test
    void teste10_ingressosPagosContamComoVendidos() {
        Pedido pedido = comprar(inteira, 3);
        vendas.pagar(pedido);
        assertEquals(3, lote.calcularVendidos());
        assertEquals(3, evento.calcularTotalVendido());
        assertEquals(97, evento.calcularIngressosRestantes());
    }

    @Test
    void teste11_reservaPendenteNaoContaComoVendida() {
        comprar(inteira, 2); // sem pagar
        assertEquals(0, lote.calcularVendidos());
    }

    @Test
    void teste12_ingressoCanceladoNaoContaComoVendido() {
        Pedido pedido = comprar(inteira, 2);
        vendas.pagar(pedido);
        pedido.getIngressos().get(0).cancelar(DATA_EVENTO.minusDays(10));
        assertEquals(1, lote.calcularVendidos());
    }

    // ---------- US06: comprar ingresso ----------

    @Test
    void teste13_totalDoPedidoReservaVagasEPrazoDe10Minutos() {
        Pedido pedido = comprar(inteira, 2);
        assertValor("200.00", pedido.getValorTotal());
        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
        assertEquals(8, lote.getQuantidadeDisponivel());
        assertEquals(AGORA.plusMinutes(10), pedido.getDataExpiracaoReserva());
    }

    @Test
    void teste14_compraComTiposDiferentes() {
        Map<TipoIngresso, Integer> itens = new LinkedHashMap<>();
        itens.put(inteira, 1);
        itens.put(meia, 1);
        itens.put(vip, 1);
        Pedido pedido = vendas.iniciarCompra(lote, itens);
        assertValor("280.00", pedido.getValorTotal()); // 100 + 50 + 130
    }

    @Test
    void teste15_compraDeTodoOLoteEAceita() {
        comprar(inteira, 10); // n ingressos disponíveis
        assertEquals(0, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste16_compraAlemDoLoteERecusada() {
        assertThrows(RegraDeNegocioException.class, () -> comprar(inteira, 11)); // n + 1
        assertEquals(10, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste17_compraForaDoPeriodoDeVendaERecusada() {
        relogio.definir(FIM_VENDA.plusSeconds(1));
        assertThrows(RegraDeNegocioException.class, () -> comprar(inteira, 1));
    }

    @Test
    void teste18_quantidadeZeroERecusada() {
        assertThrows(RegraDeNegocioException.class, () -> comprar(inteira, 0));
    }

    // ---------- US07: pagar o pedido (simulado) ----------

    @Test
    void teste19_pagamentoAprovadoGeraIngressosPagosComCodigoUnico() {
        Pedido pedido = comprar(inteira, 2);
        assertTrue(vendas.pagar(pedido));
        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatus());
        Ingresso primeiro = pedido.getIngressos().get(0);
        Ingresso segundo = pedido.getIngressos().get(1);
        assertEquals(StatusIngresso.PAGO, primeiro.getStatus());
        assertEquals(StatusIngresso.PAGO, segundo.getStatus());
        assertNotEquals(primeiro.getCodigoUnico(), segundo.getCodigoUnico());
    }

    @Test
    void teste20_pagamentoRecusadoDevolveAsVagas() {
        operadora.setAprovarSempre(false);
        Pedido pedido = comprar(inteira, 2);
        assertFalse(vendas.pagar(pedido));
        assertEquals(StatusPedido.RECUSADO, pedido.getStatus());
        assertEquals(10, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste21_pagamentoNoLimiteDos10MinutosEAceito() {
        Pedido pedido = comprar(inteira, 1);
        relogio.avancar(Duration.ofMinutes(10));
        assertTrue(vendas.pagar(pedido));
    }

    @Test
    void teste22_pagamentoAposOPrazoERecusadoEDevolveAsVagas() {
        Pedido pedido = comprar(inteira, 2);
        relogio.avancar(Duration.ofMinutes(10).plusSeconds(1));
        assertFalse(vendas.pagar(pedido));
        assertEquals(StatusPedido.EXPIRADO, pedido.getStatus());
        assertEquals(10, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste23_pedidoJaPagoNaoPodeSerPagoDeNovo() {
        Pedido pedido = comprar(inteira, 1);
        vendas.pagar(pedido);
        assertThrows(RegraDeNegocioException.class, () -> vendas.pagar(pedido));
    }

    // ---------- US08: cancelar ingresso (Strategy de reembolso) ----------

    @Test
    void teste24_maisDeSeteDiasReembolsa100EDevolveAVaga() {
        Ingresso ingresso = ingressoPago();
        assertEquals(9, lote.getQuantidadeDisponivel());
        BigDecimal reembolso = ingresso.cancelar(DATA_EVENTO.minusDays(8));
        assertValor("100.00", reembolso);
        assertEquals(StatusIngresso.CANCELADO, ingresso.getStatus());
        assertEquals(10, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste25_exatamenteSeteDiasReembolsa50() {
        assertValor("50.00", ingressoPago().cancelar(DATA_EVENTO.minusDays(7)));
    }

    @Test
    void teste26_exatamente48HorasReembolsa50() {
        assertValor("50.00", ingressoPago().cancelar(DATA_EVENTO.minusHours(48)));
    }

    @Test
    void teste27_menosDe48HorasNaoReembolsa() {
        assertValor("0.00", ingressoPago().cancelar(DATA_EVENTO.minusHours(48).plusSeconds(1)));
    }

    @Test
    void teste28_ingressoNaoPagoNaoPodeSerCancelado() {
        Ingresso reservado = comprar(inteira, 1).getIngressos().get(0);
        assertThrows(RegraDeNegocioException.class, () -> reservado.cancelar(DATA_EVENTO.minusDays(10)));
    }

    @Test
    void teste29_ingressoUtilizadoNaoPodeSerCancelado() {
        Ingresso ingresso = ingressoPago();
        portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L);
        assertThrows(RegraDeNegocioException.class, () -> ingresso.cancelar(DATA_EVENTO.minusDays(10)));
    }

    @Test
    void teste30_ingressoCanceladoNaoPodeSerCanceladoDeNovo() {
        Ingresso ingresso = ingressoPago();
        ingresso.cancelar(DATA_EVENTO.minusDays(10));
        assertThrows(RegraDeNegocioException.class, () -> ingresso.cancelar(DATA_EVENTO.minusDays(10)));
    }

    // ---------- US09: check-in (State do ingresso) ----------

    @Test
    void teste31_checkInValidoMarcaComoUtilizado() {
        Ingresso ingresso = ingressoPago();
        portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L);
        assertEquals(StatusIngresso.UTILIZADO, ingresso.getStatus());
    }

    @Test
    void teste32_checkInDuplicadoERecusado() {
        Ingresso ingresso = ingressoPago();
        portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L);
        assertThrows(RegraDeNegocioException.class,
                () -> portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L));
    }

    @Test
    void teste33_checkInDeIngressoNaoPagoERecusado() {
        Ingresso reservado = comprar(inteira, 1).getIngressos().get(0);
        assertThrows(RegraDeNegocioException.class,
                () -> portaria.registrarCheckIn(reservado.getCodigoUnico(), 1L));
    }

    @Test
    void teste34_checkInDeIngressoCanceladoERecusado() {
        Ingresso ingresso = ingressoPago();
        ingresso.cancelar(DATA_EVENTO.minusDays(10));
        assertThrows(RegraDeNegocioException.class,
                () -> portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L));
    }

    @Test
    void teste35_checkInDeOutroEventoERecusado() {
        Ingresso ingresso = ingressoPago();
        assertThrows(RegraDeNegocioException.class,
                () -> portaria.registrarCheckIn(ingresso.getCodigoUnico(), 99L));
    }

    // ---------- US10: consultar situação do ingresso ----------

    @Test
    void teste36_consultaDeCodigoExistente() {
        Ingresso ingresso = ingressoPago();
        Ingresso encontrado = portaria.consultarIngresso(ingresso.getCodigoUnico());
        assertSame(ingresso, encontrado);
        assertEquals(StatusIngresso.PAGO, encontrado.getStatus());
    }

    @Test
    void teste37_consultaDeCodigoInexistente() {
        assertThrows(IngressoNaoEncontradoException.class, () -> portaria.consultarIngresso("NAO-EXISTE"));
    }

    // ---------- Comprovante do pedido (saída externa) ----------

    @Test
    void teste38_comprovanteTemOsCodigosEOTotal() {
        Pedido pedido = comprar(inteira, 2);
        vendas.pagar(pedido);
        String comprovante = pedido.gerarComprovante();
        assertTrue(comprovante.contains(pedido.getIngressos().get(0).getCodigoUnico()));
        assertTrue(comprovante.contains(pedido.getIngressos().get(1).getCodigoUnico()));
        assertTrue(comprovante.contains("200"));
    }

    // ---------- US06/US07: expiração de reservas (VendaService) e estado EXPIRADO ----------

    @Test
    void teste39_expirarReservasVencidasDevolveAsVagasSoDoPedidoVencido() {
        Pedido vencido = comprar(inteira, 2);
        relogio.avancar(Duration.ofMinutes(10).plusSeconds(1));
        Pedido noPrazo = comprar(inteira, 3); // criado agora: reserva ainda vale
        vendas.expirarReservasVencidas(List.of(vencido, noPrazo));
        assertEquals(StatusPedido.EXPIRADO, vencido.getStatus());
        assertEquals(StatusPedido.PENDENTE, noPrazo.getStatus());
        assertEquals(7, lote.getQuantidadeDisponivel()); // 10 - 2 - 3 + 2 devolvidas
    }

    @Test
    void teste40_expirarReservasRespeitaOLimiteEIgnoraPedidoPago() {
        Pedido pago = comprar(inteira, 1);
        vendas.pagar(pago);
        Pedido pendente = comprar(inteira, 1);
        List<Pedido> pedidos = List.of(pago, pendente);

        relogio.avancar(Duration.ofMinutes(10)); // exatamente no limite: ainda vale
        vendas.expirarReservasVencidas(pedidos);
        assertEquals(StatusPedido.PENDENTE, pendente.getStatus());
        assertEquals(8, lote.getQuantidadeDisponivel());

        relogio.avancar(Duration.ofSeconds(1)); // 1 segundo depois do limite
        vendas.expirarReservasVencidas(pedidos);
        assertEquals(StatusPedido.EXPIRADO, pendente.getStatus());
        assertEquals(StatusPedido.CONFIRMADO, pago.getStatus()); // pedido pago nunca expira
        assertEquals(9, lote.getQuantidadeDisponivel());
    }

    @Test
    void teste41_ingressoExpiradoRecusaTodasAsOperacoes() {
        Pedido pedido = comprar(inteira, 1);
        Ingresso ingresso = pedido.getIngressos().get(0);
        relogio.avancar(Duration.ofMinutes(10).plusSeconds(1));
        vendas.expirarReservasVencidas(List.of(pedido));
        assertEquals(StatusIngresso.EXPIRADO, ingresso.getStatus());

        assertThrows(RegraDeNegocioException.class, ingresso::confirmarPagamento);
        assertThrows(RegraDeNegocioException.class, ingresso::expirar);
        assertThrows(RegraDeNegocioException.class, () -> ingresso.cancelar(DATA_EVENTO.minusDays(10)));
        assertThrows(RegraDeNegocioException.class,
                () -> portaria.registrarCheckIn(ingresso.getCodigoUnico(), 1L));
        assertEquals(10, lote.getQuantidadeDisponivel()); // as recusas não mexem nas vagas
    }
}
