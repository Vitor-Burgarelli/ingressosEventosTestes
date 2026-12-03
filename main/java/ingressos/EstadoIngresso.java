package ingressos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** State: comportamento do ingresso conforme seu status. */
public interface EstadoIngresso {
    void confirmarPagamento(Ingresso ingresso);
    void expirar(Ingresso ingresso);
    BigDecimal cancelar(Ingresso ingresso, LocalDateTime agora);
    void realizarCheckIn(Ingresso ingresso, Long eventoId);
    StatusIngresso getStatus();
}
