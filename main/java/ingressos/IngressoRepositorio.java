package ingressos;

import java.util.Optional;

public interface IngressoRepositorio {
    void salvar(Ingresso ingresso);
    Optional<Ingresso> buscarPorCodigo(String codigo);
}
