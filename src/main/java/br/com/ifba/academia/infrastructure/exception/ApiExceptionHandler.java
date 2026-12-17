package br.com.ifba.academia.infrastructure.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> tratarRegraDeNegocio(
            BusinessException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> tratarRecursoNaoEncontrado(
            ResourceNotFoundException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> tratarConflito(
            ConflictException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> tratarViolacaoDeIntegridade(
            DataIntegrityViolationException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.CONFLICT,
                "A operação conflita com um registro ou regra de integridade existente.", request);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> tratarNaoAutorizado(
            UnauthorizedException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.UNAUTHORIZED, exception.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> tratarAcessoNegado(
            AccessDeniedException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.FORBIDDEN, "Acesso não autorizado.", request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> tratarErroHttp(
            ResponseStatusException exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        return construirResposta(status, exception.getReason(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> tratarValidacao(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        String mensagem = exception.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(erro -> erro.getField()))
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining("; "));
        if (mensagem.isBlank()) {
            mensagem = "Os dados enviados são inválidos.";
        }
        return construirResposta(HttpStatus.BAD_REQUEST, mensagem, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> tratarArgumentoInvalido(
            IllegalArgumentException exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> tratarErroInterno(
            Exception exception, HttpServletRequest request) {
        return construirResposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível processar a solicitação.", request);
    }

    private ResponseEntity<ErrorResponse> construirResposta(
            HttpStatus status, String mensagem, HttpServletRequest request) {
        ErrorResponse corpo = new ErrorResponse(
                Instant.now(), status.value(), status.getReasonPhrase(),
                mensagem == null || mensagem.isBlank() ? status.getReasonPhrase() : mensagem,
                request.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
