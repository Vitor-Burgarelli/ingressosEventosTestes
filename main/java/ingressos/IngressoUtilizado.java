package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IngressoUtilizado implements EstadoIngresso {
    @Override
    public void confirmarPagamento(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso já utilizado");
    }

    @Override
    public void expirar(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso já utilizado");
    }

    @Override
    public BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora) {
        throw new RegraDeNegocioException("Ingresso já utilizado não pode ser cancelado");
    }

    @Override
    public void realizarCheckIn(Ingresso ingresso, Long eventoId) {
        throw new RegraDeNegocioException("Check-in duplicado: ingresso já utilizado");
    }

    @Override
    public StatusIngresso getStatus() { return StatusIngresso.UTILIZADO; }
}
