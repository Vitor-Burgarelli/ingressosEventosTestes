package ingressos;

import java.math.BigDecimal;

/** Strategy: regra de reembolso conforme a antecedência do cancelamento. */
public interface PoliticaReembolso {
    BigDecimal calcular(BigDecimal valorPago);
}
