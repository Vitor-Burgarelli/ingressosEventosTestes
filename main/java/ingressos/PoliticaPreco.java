package ingressos;

import java.math.BigDecimal;

/** Strategy: regra de cálculo do preço por tipo de ingresso. */
public interface PoliticaPreco {
    BigDecimal calcular(BigDecimal precoBase);
}
