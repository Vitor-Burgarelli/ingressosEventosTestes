package ingressos;

import java.time.Duration;

/**
 * Factory: escolhe a política de reembolso (US08).
 * &gt; 7 dias: 100% | de 7 dias (inclusive) até 48h (inclusive): 50% | &lt; 48h: sem reembolso.
 */
public class PoliticaReembolsoFactory {
    private static final Duration SETE_DIAS = Duration.ofDays(7);
    private static final Duration QUARENTA_E_OITO_HORAS = Duration.ofHours(48);

    private PoliticaReembolsoFactory() { }

    public static PoliticaReembolso criar(Duration antecedencia) {
        if (antecedencia.compareTo(SETE_DIAS) > 0) {
            return new Reembolso100();
        }
        if (antecedencia.compareTo(QUARENTA_E_OITO_HORAS) >= 0) {
            return new Reembolso50();
        }
        return new SemReembolso();
    }
}
