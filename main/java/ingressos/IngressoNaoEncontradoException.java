package ingressos;

/** Lançada quando o código de um ingresso não existe (US10). */
public class IngressoNaoEncontradoException extends RuntimeException {
    public IngressoNaoEncontradoException(String codigo) {
        super("Ingresso não encontrado: " + codigo);
    }
}
