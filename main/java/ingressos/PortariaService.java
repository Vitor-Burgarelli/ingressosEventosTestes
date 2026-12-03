package ingressos;

public class PortariaService {
    private final IngressoRepositorio repositorio;
    private final Relogio relogio;

    public PortariaService(IngressoRepositorio repositorio, Relogio relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    /** US09: valida e registra a entrada pelo código do ingresso. */
    public void registrarCheckIn(String codigo, Long eventoId) {
        consultarIngresso(codigo).realizarCheckIn(eventoId);
    }

    /** US10: consulta pelo código; inexistente lança IngressoNaoEncontradoException. */
    public Ingresso consultarIngresso(String codigo) {
        return repositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IngressoNaoEncontradoException(codigo));
    }
}
