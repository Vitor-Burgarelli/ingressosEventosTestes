package ingressos;

/** Violação de uma regra de negócio (ex.: lote sem vagas, check-in duplicado). */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
