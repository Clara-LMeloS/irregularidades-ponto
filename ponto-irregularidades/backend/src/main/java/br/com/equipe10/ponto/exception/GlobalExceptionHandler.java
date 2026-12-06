package br.com.equipe10.ponto.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // TODO (Clara): um @ExceptionHandler para cada caso, devolvendo ErroResponse:
    //   RegraNegocioException              -> 422
    //   RecursoNaoEncontradoException      -> 404
    //   MethodArgumentNotValidException    -> 400 (listar campos invalidos em "detalhes")
    //   HttpMessageNotReadableException    -> 400
    //   Exception (qualquer outra)         -> 500 com mensagem amigavel
}
