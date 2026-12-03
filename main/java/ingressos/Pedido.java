package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {
    private final Long id;
    private final LocalDateTime dataCriacao;
    private final LocalDateTime dataExpiracaoReserva;
    private BigDecimal valorTotal = BigDecimal.ZERO.setScale(2);
    private StatusPedido status = StatusPedido.PENDENTE;
    private final List<Ingresso> ingressos = new ArrayList<>();

    public Pedido(Long id, LocalDateTime dataCriacao, LocalDateTime dataExpiracaoReserva) {
        this.id = id;
        this.dataCriacao = dataCriacao;
        this.dataExpiracaoReserva = dataExpiracaoReserva;
    }

    public void adicionarIngresso(Ingresso ingresso) {
        exigirPendente();
        ingressos.add(ingresso);
        valorTotal = calcularValorTotal();
    }

    /** Soma dos preços de cada ingresso, conforme o tipo (US06). */
    public BigDecimal calcularValorTotal() {
        return ingressos.stream().map(Ingresso::getValorPago)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public boolean reservaExpirada(LocalDateTime agora) {
        return agora.isAfter(dataExpiracaoReserva);
    }

    public void confirmarPagamento() {
        exigirPendente();
        ingressos.forEach(Ingresso::confirmarPagamento);
        status = StatusPedido.CONFIRMADO;
    }

    /** Pagamento recusado: não gera ingressos e devolve as vagas ao lote (US07). */
    public void recusarPagamento() {
        exigirPendente();
        ingressos.forEach(Ingresso::expirar);
        status = StatusPedido.RECUSADO;
    }

    public void expirarReserva() {
        exigirPendente();
        ingressos.forEach(Ingresso::expirar);
        status = StatusPedido.EXPIRADO;
    }

    public String gerarComprovante() {
        StringBuilder sb = new StringBuilder();
        sb.append("COMPROVANTE DO PEDIDO #").append(id).append('\n');
        sb.append("Status: ").append(status).append('\n');
        for (Ingresso i : ingressos) {
            sb.append(i.getCodigoUnico()).append(" - ")
              .append(i.getTipo().getCategoria()).append(" - R$ ")
              .append(i.getValorPago()).append('\n');
        }
        sb.append("Total: R$ ").append(valorTotal);
        return sb.toString();
    }

    private void exigirPendente() {
        if (status != StatusPedido.PENDENTE) {
            throw new RegraDeNegocioException("Pedido não está pendente: " + status);
        }
    }

    public Long getId() { return id; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public LocalDateTime getDataExpiracaoReserva() { return dataExpiracaoReserva; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public StatusPedido getStatus() { return status; }
    public List<Ingresso> getIngressos() { return Collections.unmodifiableList(ingressos); }
}
