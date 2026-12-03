package ingressos;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Reembolso50 implements PoliticaReembolso {
    @Override
    public BigDecimal calcular(BigDecimal valorPago) {
        return valorPago.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
    }
}
