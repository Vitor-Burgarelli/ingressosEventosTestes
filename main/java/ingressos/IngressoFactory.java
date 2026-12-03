package ingressos;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/** Factory: cria o ingresso com código único e preço calculado pelo tipo. */
public class IngressoFactory {
    private final AtomicLong sequencia = new AtomicLong(1);

    public Ingresso criar(TipoIngresso tipo, Lote lote, Pedido pedido) {
        String codigo = "ING-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        Ingresso ingresso = new Ingresso(sequencia.getAndIncrement(), codigo,
                lote.calcularPrecoPorTipo(tipo), tipo, lote, pedido);
        lote.registrarIngresso(ingresso);
        return ingresso;
    }
}
