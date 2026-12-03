package ingressos;

import java.math.BigDecimal;

public class TipoIngresso {
    private final Long id;
    private final CategoriaIngresso categoria;
    private final PoliticaPreco politicaPreco;

    public TipoIngresso(Long id, CategoriaIngresso categoria, PoliticaPreco politicaPreco) {
        if (categoria == null || politicaPreco == null) {
            throw new RegraDeNegocioException("Categoria e política de preço são obrigatórias");
        }
        this.id = id;
        this.categoria = categoria;
        this.politicaPreco = politicaPreco;
    }

    /** Cria o tipo com a política de preço padrão da categoria (US03). */
    public static TipoIngresso padrao(Long id, CategoriaIngresso categoria) {
        PoliticaPreco politica = switch (categoria) {
            case INTEIRA -> new PrecoInteira();
            case MEIA_ENTRADA -> new PrecoMeia();
            case VIP -> new PrecoVip();
        };
        return new TipoIngresso(id, categoria, politica);
    }

    public BigDecimal calcularPrecoFinal(BigDecimal precoBase) {
        return politicaPreco.calcular(precoBase);
    }

    public Long getId() { return id; }
    public CategoriaIngresso getCategoria() { return categoria; }
    public PoliticaPreco getPoliticaPreco() { return politicaPreco; }
}
