package ingressos;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class VendaService {
    private final int tempoReservaMinutos;
    private final OperadoraPagamento operadora;
    private final Relogio relogio;
    private final IngressoRepositorio repositorio;
    private final IngressoFactory ingressoFactory;
    private final AtomicLong sequenciaPedido = new AtomicLong(1);

    public VendaService(OperadoraPagamento operadora, Relogio relogio,
                        IngressoRepositorio repositorio, IngressoFactory ingressoFactory,
                        int tempoReservaMinutos) {
        this.operadora = operadora;
        this.relogio = relogio;
        this.repositorio = repositorio;
        this.ingressoFactory = ingressoFactory;
        this.tempoReservaMinutos = tempoReservaMinutos;
    }

    public VendaService(OperadoraPagamento operadora, Relogio relogio,
                        IngressoRepositorio repositorio, IngressoFactory ingressoFactory) {
        this(operadora, relogio, repositorio, ingressoFactory, 10);
    }

    /** US06: valida período e disponibilidade, reserva as vagas e cria o pedido pendente. */
    public Pedido iniciarCompra(Lote lote, Map<TipoIngresso, Integer> quantidades) {
        if (quantidades == null || quantidades.isEmpty()) {
            throw new RegraDeNegocioException("Informe ao menos um ingresso");
        }
        int total = 0;
        for (int q : quantidades.values()) {
            if (q <= 0) {
                throw new RegraDeNegocioException("Quantidade deve ser maior que zero");
            }
            total += q;
        }
        var agora = relogio.agora();
        if (!lote.estaNoPeriodoDeVenda(agora)) {
            throw new RegraDeNegocioException("Lote fora do período de venda");
        }
        lote.reservarVagas(total); // lança exceção se não houver ingressos suficientes

        Pedido pedido = new Pedido(sequenciaPedido.getAndIncrement(), agora, agora.plusMinutes(tempoReservaMinutos));
        quantidades.forEach((tipo, qtd) -> {
            for (int i = 0; i < qtd; i++) {
                Ingresso ingresso = ingressoFactory.criar(tipo, lote, pedido);
                pedido.adicionarIngresso(ingresso);
                repositorio.salvar(ingresso);
            }
        });
        return pedido;
    }

    /** US07: reserva expirada é recusada; aprovado confirma; recusado devolve as vagas. */
    public boolean pagar(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraDeNegocioException("Pedido não está pendente: " + pedido.getStatus());
        }
        if (pedido.reservaExpirada(relogio.agora())) {
            pedido.expirarReserva();
            return false;
        }
        if (operadora.processarPagamento(pedido.getId(), pedido.getValorTotal())) {
            pedido.confirmarPagamento();
            return true;
        }
        pedido.recusarPagamento();
        return false;
    }

    public void expirarReservasVencidas(List<Pedido> pedidos) {
        var agora = relogio.agora();
        for (Pedido p : pedidos) {
            if (p.getStatus() == StatusPedido.PENDENTE && p.reservaExpirada(agora)) {
                p.expirarReserva();
            }
        }
    }

    public int getTempoReservaMinutos() { return tempoReservaMinutos; }
}
