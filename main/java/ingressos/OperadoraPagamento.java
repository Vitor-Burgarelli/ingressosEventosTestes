package ingressos;

import java.math.BigDecimal;

/** Interface do sistema externo (AIE) — trocável por um gateway real. */
public interface OperadoraPagamento {
    boolean processarPagamento(Long pedidoId, BigDecimal valor);
}
