package br.com.ifba.academia.usuario.dto;

import lombok.Data;

@Data
public class UsuarioLoginRequestDto {
    private String login;
    private String senha;
}
