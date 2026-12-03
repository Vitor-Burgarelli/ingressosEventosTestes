package ingressos;

import java.math.BigDecimal;

public class PagamentoSimulado implements OperadoraPagamento {
    private boolean aprovarSempre;

    public PagamentoSimulado(boolean aprovarSempre) { this.aprovarSempre = aprovarSempre; }

    public void setAprovarSempre(boolean aprovarSempre) { this.aprovarSempre = aprovarSempre; }

    @Override
    public boolean processarPagamento(Long pedidoId, BigDecimal valor) {
        return aprovarSempre;
    }
}
