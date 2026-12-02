package br.com.ifba.academia.usuario.dto;

public record UsuarioLoginResponseDto(UsuarioGetResponseDto usuario, String token) { }
