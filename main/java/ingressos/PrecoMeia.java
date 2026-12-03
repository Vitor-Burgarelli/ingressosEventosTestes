package ingressos;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Meia-entrada: 50% do valor da inteira (US03). */
public class PrecoMeia implements PoliticaPreco {
    @Override
    public BigDecimal calcular(BigDecimal precoBase) {
        return precoBase.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
    }
}
