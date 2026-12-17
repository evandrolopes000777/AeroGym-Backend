package br.com.ifba.academia.infrastructure.security;

public record UsuarioAutenticado(Long usuarioId, Long pessoaId, String perfil, String tokenHash) { }
