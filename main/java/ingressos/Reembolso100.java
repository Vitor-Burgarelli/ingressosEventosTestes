package ingressos;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Reembolso100 implements PoliticaReembolso {
    @Override
    public BigDecimal calcular(BigDecimal valorPago) {
        return valorPago.setScale(2, RoundingMode.HALF_UP);
    }
}
