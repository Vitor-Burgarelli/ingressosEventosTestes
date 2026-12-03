package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Lote {
    private final Long id;
    private final BigDecimal precoBase;
    private final int quantidadeTotal;
    private int quantidadeDisponivel;
    private final LocalDateTime inicioVenda;
    private final LocalDateTime fimVenda;
    private Evento evento;
    private final List<Ingresso> ingressos = new ArrayList<>();

    public Lote(Long id, BigDecimal precoBase, int quantidadeTotal,
                LocalDateTime inicioVenda, LocalDateTime fimVenda) {
        if (precoBase == null || precoBase.signum() < 0) {
            throw new RegraDeNegocioException("Preço base inválido");
        }
        if (quantidadeTotal <= 0) {
            throw new RegraDeNegocioException("A quantidade do lote deve ser maior que zero");
        }
        if (inicioVenda == null || fimVenda == null || !fimVenda.isAfter(inicioVenda)) {
            throw new RegraDeNegocioException("Período de venda inválido");
        }
        this.id = id;
        this.precoBase = precoBase;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeTotal;
        this.inicioVenda = inicioVenda;
        this.fimVenda = fimVenda;
    }

    public boolean estaNoPeriodoDeVenda(LocalDateTime agora) {
        return !agora.isBefore(inicioVenda) && !agora.isAfter(fimVenda);
    }

    /** Desconta vagas da disponibilidade (reserva). */
    public void reservarVagas(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraDeNegocioException("Quantidade deve ser maior que zero");
        }
        if (quantidade > quantidadeDisponivel) {
            throw new RegraDeNegocioException("Lote sem ingressos suficientes");
        }
        quantidadeDisponivel -= quantidade;
    }

    /** Devolve vagas ao lote (expiração, recusa ou cancelamento). */
    public void liberarVagas(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraDeNegocioException("Quantidade deve ser maior que zero");
        }
        if (quantidadeDisponivel + quantidade > quantidadeTotal) {
            throw new RegraDeNegocioException("Liberação excede a quantidade total do lote");
        }
        quantidadeDisponivel += quantidade;
    }

    public BigDecimal calcularPrecoPorTipo(TipoIngresso tipo) {
        return tipo.calcularPrecoFinal(precoBase);
    }

    void registrarIngresso(Ingresso ingresso) {
        ingressos.add(ingresso);
    }

    /** Ingressos pagos e não cancelados (pagos + utilizados) — US04. */
    public int calcularVendidos() {
        return (int) ingressos.stream()
                .filter(i -> i.getStatus() == StatusIngresso.PAGO || i.getStatus() == StatusIngresso.UTILIZADO)
                .count();
    }

    void setEvento(Evento evento) { this.evento = evento; }

    public Long getId() { return id; }
    public BigDecimal getPrecoBase() { return precoBase; }
    public int getQuantidadeTotal() { return quantidadeTotal; }
    public int getQuantidadeDisponivel() { return quantidadeDisponivel; }
    public LocalDateTime getInicioVenda() { return inicioVenda; }
    public LocalDateTime getFimVenda() { return fimVenda; }
    public Evento getEvento() { return evento; }
    public List<Ingresso> getIngressos() { return Collections.unmodifiableList(ingressos); }
}
