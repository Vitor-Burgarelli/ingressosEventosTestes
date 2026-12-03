package ingressos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Evento {
    private final Long id;
    private final String nome;
    private final LocalDateTime data;
    private final String local;
    private final int capacidade;
    private final String organizador;
    private final List<Lote> lotes = new ArrayList<>();

    public Evento(Long id, String nome, LocalDateTime data, String local, int capacidade, String organizador) {
        this.id = id;
        this.nome = nome;
        this.data = data;
        this.local = local;
        this.capacidade = capacidade;
        this.organizador = organizador;
    }

    /** US02: soma dos lotes ≤ capacidade; venda termina antes do evento. */
    public void adicionarLote(Lote lote) {
        if (!lote.getFimVenda().isBefore(data)) {
            throw new RegraDeNegocioException("O período de venda deve terminar antes do início do evento");
        }
        int somaAtual = lotes.stream().mapToInt(Lote::getQuantidadeTotal).sum();
        if (somaAtual + lote.getQuantidadeTotal() > capacidade) {
            throw new RegraDeNegocioException("A soma dos lotes ultrapassa a capacidade do evento");
        }
        lote.setEvento(this);
        lotes.add(lote);
    }

    public int calcularTotalVendido() {
        return lotes.stream().mapToInt(Lote::calcularVendidos).sum();
    }

    public int calcularIngressosRestantes() {
        return capacidade - calcularTotalVendido();
    }

    /** US01: nome e local preenchidos, capacidade &gt; 0 e data futura. */
    public boolean validarDados() {
        return nome != null && !nome.isBlank()
                && local != null && !local.isBlank()
                && capacidade > 0
                && data != null && data.isAfter(LocalDateTime.now());
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public LocalDateTime getData() { return data; }
    public String getLocal() { return local; }
    public int getCapacidade() { return capacidade; }
    public String getOrganizador() { return organizador; }
    public List<Lote> getLotes() { return Collections.unmodifiableList(lotes); }
}
