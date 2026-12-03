package ingressos;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class IngressoRepositorioMemoria implements IngressoRepositorio {
    private final Map<String, Ingresso> dados = new HashMap<>();

    @Override
    public void salvar(Ingresso ingresso) { dados.put(ingresso.getCodigoUnico(), ingresso); }

    @Override
    public Optional<Ingresso> buscarPorCodigo(String codigo) { return Optional.ofNullable(dados.get(codigo)); }
}
