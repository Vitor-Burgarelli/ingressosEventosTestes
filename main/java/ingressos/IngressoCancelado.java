package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IngressoCancelado implements EstadoIngresso {
    @Override
    public void confirmarPagamento(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso cancelado");
    }

    @Override
    public void expirar(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso cancelado");
    }

    @Override
    public BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora) {
        throw new RegraDeNegocioException("Ingresso já cancelado");
    }

    @Override
    public void realizarCheckIn(Ingresso ingresso, Long eventoId) {
        throw new RegraDeNegocioException("Check-in recusado: ingresso cancelado");
    }

    @Override
    public StatusIngresso getStatus() { return StatusIngresso.CANCELADO; }
}
