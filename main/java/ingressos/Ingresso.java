package ingressos;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public class Ingresso {
    private final Long id;
    private final String codigoUnico;
    private final BigDecimal valorPago;
    private final TipoIngresso tipo;
    private final Lote lote;
    private final Pedido pedido;
    private EstadoIngresso estado = new IngressoReservado();

    public Ingresso(Long id, String codigoUnico, BigDecimal valorPago,
                    TipoIngresso tipo, Lote lote, Pedido pedido) {
        this.id = id;
        this.codigoUnico = codigoUnico;
        this.valorPago = valorPago;
        this.tipo = tipo;
        this.lote = lote;
        this.pedido = pedido;
    }

    public void confirmarPagamento() { estado.confirmarPagamento(this); }

    public void expirar() { estado.expirar(this); }

    /** Reembolso conforme a antecedência até o início do evento (US08). */
    public BigDecimal calcularReembolso(LocalDateTime agora) {
        Duration antecedencia = Duration.between(agora, lote.getEvento().getData());
        return PoliticaReembolsoFactory.criar(antecedencia).calcular(valorPago);
    }

    /** Cancela e devolve o valor reembolsado. */
    public BigDecimal cancelar(LocalDateTime agora) { return estado.cancelar(this, agora); }

    public void realizarCheckIn(Long eventoId) { estado.realizarCheckIn(this, eventoId); }

    public StatusIngresso getStatus() { return estado.getStatus(); }

    void setEstado(EstadoIngresso estado) { this.estado = estado; }

    public Long getId() { return id; }
    public String getCodigoUnico() { return codigoUnico; }
    public BigDecimal getValorPago() { return valorPago; }
    public TipoIngresso getTipo() { return tipo; }
    public Lote getLote() { return lote; }
    public Pedido getPedido() { return pedido; }
}
