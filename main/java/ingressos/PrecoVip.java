package ingressos;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** VIP: acréscimo percentual sobre a inteira (US03). Ex.: 0.30 = +30%. */
public class PrecoVip implements PoliticaPreco {
    public static final BigDecimal ACRESCIMO_PADRAO = new BigDecimal("0.30");
    private final BigDecimal percentualAcrescimo;

    public PrecoVip() {
        this(ACRESCIMO_PADRAO);
    }

    public PrecoVip(BigDecimal percentualAcrescimo) {
        if (percentualAcrescimo == null || percentualAcrescimo.signum() <= 0) {
            throw new RegraDeNegocioException("O acréscimo do VIP deve ser maior que zero");
        }
        this.percentualAcrescimo = percentualAcrescimo;
    }

    public BigDecimal getPercentualAcrescimo() {
        return percentualAcrescimo;
    }

    @Override
    public BigDecimal calcular(BigDecimal precoBase) {
        return precoBase.multiply(BigDecimal.ONE.add(percentualAcrescimo)).setScale(2, RoundingMode.HALF_UP);
    }
}
