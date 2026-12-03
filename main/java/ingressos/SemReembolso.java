package ingressos;

import java.math.BigDecimal;

public class SemReembolso implements PoliticaReembolso {
    @Override
    public BigDecimal calcular(BigDecimal valorPago) {
        return BigDecimal.ZERO.setScale(2);
    }
}
