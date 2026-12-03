package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IngressoReservado implements EstadoIngresso {
    @Override
    public void confirmarPagamento(Ingresso ingresso) {
        ingresso.setEstado(new IngressoPago());
    }

    @Override
    public void expirar(Ingresso ingresso) {
        ingresso.getLote().liberarVagas(1);
        ingresso.setEstado(new IngressoExpirado());
    }

    @Override
    public BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora) {
        throw new RegraDeNegocioException("Só é possível cancelar ingresso com status pago");
    }

    @Override
    public void realizarCheckIn(Ingresso ingresso, Long eventoId) {
        throw new RegraDeNegocioException("Check-in recusado: ingresso não está pago");
    }

    @Override
    public StatusIngresso getStatus() { return StatusIngresso.RESERVADO; }
}
