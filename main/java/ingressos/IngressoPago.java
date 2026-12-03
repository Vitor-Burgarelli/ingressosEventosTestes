package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IngressoPago implements EstadoIngresso {
    @Override
    public void confirmarPagamento(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso já está pago");
    }

    @Override
    public void expirar(Ingresso ingresso) {
        throw new RegraDeNegocioException("Ingresso pago não pode expirar");
    }

    @Override
    public BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora) {
        BigDecimal reembolso = ingresso.calcularReembolso(agora);
        ingresso.setEstado(new IngressoCancelado());
        ingresso.getLote().liberarVagas(1);
        return reembolso;
    }

    @Override
    public void realizarCheckIn(Ingresso ingresso, Long eventoId) {
        Long eventoDoIngresso = ingresso.getLote().getEvento().getId();
        if (!eventoDoIngresso.equals(eventoId)) {
            throw new RegraDeNegocioException("Check-in recusado: ingresso é de outro evento");
        }
        ingresso.setEstado(new IngressoUtilizado());
    }

    @Override
    public StatusIngresso getStatus() { return StatusIngresso.PAGO; }
}
