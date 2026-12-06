package br.com.equipe10.ponto.exception;

/** Id inexistente. Deve virar HTTP 404. */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
