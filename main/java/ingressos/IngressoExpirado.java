package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IngressoExpirado implements EstadoIngresso {
    @Override
    public void confirmarPagamento(Ingresso ingresso) {
        throw new RegraDeNegocioException("Reserva expirada");
    }

    @Override
    public void expirar(Ingresso ingresso) {
        throw new RegraDeNegocioException("Reserva já expirada");
    }

    @Override
    public BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora) {
        throw new RegraDeNegocioException("Só é possível cancelar ingresso com status pago");
    }

    @Override
    public void realizarCheckIn(Ingresso ingresso, Long eventoId) {
        throw new RegraDeNegocioException("Check-in recusado: reserva expirada");
    }

    @Override
    public StatusIngresso getStatus() { return StatusIngresso.EXPIRADO; }
}
