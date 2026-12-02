package br.com.ifba.academia.infrastructure.exception;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String error, String mensagem, String path) { }
