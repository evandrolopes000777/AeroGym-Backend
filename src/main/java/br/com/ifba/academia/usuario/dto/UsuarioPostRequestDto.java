package br.com.ifba.academia.usuario.dto;

import lombok.Data;

@Data
public class UsuarioPostRequestDto {
    private String login;
    private String senha;
    private String perfil;
    private Long pessoaId;
}
