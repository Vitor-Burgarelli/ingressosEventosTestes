package ingressos;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PrecoInteira implements PoliticaPreco {
    @Override
    public BigDecimal calcular(BigDecimal precoBase) {
        return precoBase.setScale(2, RoundingMode.HALF_UP);
    }
}
