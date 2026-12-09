package br.com.equipe10.ponto.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> handleRegraNegocio(
            RegraNegocioException ex) {

        ErroResponse erro = new ErroResponse(
                422,
                ex.getMessage(),
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(422).body(erro);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> handleNaoEncontrado(
            RecursoNaoEncontradoException ex) {

        ErroResponse erro = new ErroResponse(
                404,
                ex.getMessage(),
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(404).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidacao(
            MethodArgumentNotValidException ex) {

        List<String> detalhes = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField()
                        + ": "
                        + erro.getDefaultMessage())
                .toList();

        ErroResponse erro = new ErroResponse(
                400,
                "Dados inválidos.",
                detalhes,
                LocalDateTime.now()
        );

        return ResponseEntity.status(400).body(erro);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> handleJsonInvalido(
            HttpMessageNotReadableException ex) {

        ErroResponse erro = new ErroResponse(
                400,
                "Corpo da requisição inválido.",
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(400).body(erro);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> handleIntegridade(
            DataIntegrityViolationException ex) {

        ErroResponse erro = new ErroResponse(
                409,
                "Conflito: registro já cadastrado ou relacionado a outro registro.",
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(409).body(erro);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> handleAcesso() {

        ErroResponse erro = new ErroResponse(
                403,
                "Acesso negado.",
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(403).body(erro);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponse> handleStatus(
            ResponseStatusException ex) {

        ErroResponse erro = new ErroResponse(
                ex.getStatusCode().value(),
                ex.getReason(),
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(
                ex.getStatusCode()
        ).body(erro);
    }

    /** Falha ao falar com o Groq: chave inválida, limite de uso, modelo fora do ar ou sem internet. */
    @ExceptionHandler({NonTransientAiException.class, TransientAiException.class, RestClientException.class})
    public ResponseEntity<ErroResponse> handleAssistenteIndisponivel(Exception ex) {
        log.error("Falha ao chamar o Groq", ex);
        ErroResponse erro = new ErroResponse(
                503, "A assistente está indisponível no momento. Tente novamente em instantes.",
                List.of(), LocalDateTime.now());
        return ResponseEntity.status(503).body(erro);
    }

    /** Faltou um parâmetro obrigatório na URL. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> handleParametroAusente(
            MissingServletRequestParameterException ex) {

        return erroDoCliente(400, "Informe o parâmetro '" + ex.getParameterName() + "'.");
    }

    /** Valor no formato errado, como um id com letras ou uma data inválida. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> handleParametroInvalido(
            MethodArgumentTypeMismatchException ex) {

        return erroDoCliente(400, "Valor inválido para '" + ex.getName() + "'.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> handleUrlInexistente() {

        return erroDoCliente(404, "Endereço não encontrado.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> handleMetodoNaoPermitido() {

        return erroDoCliente(405, "Método HTTP não permitido para este endereço.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponse> handleFormatoNaoSuportado() {

        return erroDoCliente(415, "Envie os dados em JSON (Content-Type: application/json).");
    }

    private ResponseEntity<ErroResponse> erroDoCliente(int status, String mensagem) {
        return ResponseEntity.status(status)
                .body(new ErroResponse(status, mensagem, List.of(), LocalDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleErroInterno(
            Exception ex) {

        log.error("Erro interno não tratado", ex);

        ErroResponse erro = new ErroResponse(
                500,
                "Erro interno, tente novamente mais tarde.",
                List.of(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(500).body(erro);
    }
}