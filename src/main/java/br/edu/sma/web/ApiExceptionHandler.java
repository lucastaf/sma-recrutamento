package br.edu.sma.web;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import br.edu.sma.jade.SmaUnavailableException;
import br.edu.sma.service.exception.ConflictException;
import br.edu.sma.service.exception.GoneException;
import br.edu.sma.service.exception.InvalidInputException;
import br.edu.sma.service.exception.NotFoundException;
import br.edu.sma.web.dto.ErroDto;

/** Todos os erros da API no formato { "erro": "mensagem" }. */
@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErroDto> notFound(NotFoundException e) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErroDto> noResource(NoResourceFoundException e) {
        return erro(HttpStatus.NOT_FOUND, "Recurso não encontrado.");
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ErroDto> conflict(ConflictException e) {
        return erro(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(GoneException.class)
    ResponseEntity<ErroDto> gone(GoneException e) {
        return erro(HttpStatus.GONE, e.getMessage());
    }

    @ExceptionHandler(InvalidInputException.class)
    ResponseEntity<ErroDto> invalid(InvalidInputException e) {
        return erro(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroDto> validation(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getDefaultMessage())
            .collect(Collectors.joining(" "));
        return erro(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
        MissingServletRequestPartException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErroDto> badRequest(Exception e) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErroDto> tooLarge(MaxUploadSizeExceededException e) {
        return erro(HttpStatus.PAYLOAD_TOO_LARGE, "Arquivo muito grande (máximo de 5 MB por arquivo).");
    }

    @ExceptionHandler(SmaUnavailableException.class)
    ResponseEntity<ErroDto> unavailable(SmaUnavailableException e) {
        return erro(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErroDto> unexpected(Exception e) {
        log.error("Erro inesperado na API", e);
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Consulte o log da aplicação.");
    }

    private static ResponseEntity<ErroDto> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroDto(mensagem));
    }
}
