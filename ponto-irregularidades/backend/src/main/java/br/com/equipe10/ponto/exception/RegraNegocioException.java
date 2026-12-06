package br.com.equipe10.ponto.exception;

/** Regra de negocio quebrada. Deve virar HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
