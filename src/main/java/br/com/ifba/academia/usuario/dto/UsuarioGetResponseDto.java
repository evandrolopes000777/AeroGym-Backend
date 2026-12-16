package br.com.ifba.academia.usuario.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import lombok.Data;

@Data
public class UsuarioGetResponseDto {
    private Long id;
    private String login;
    private PerfilUsuario perfil;
    private boolean ativo;
    private PessoaResumoResponseDto pessoa;

    public Long id() { return id; }
    public String login() { return login; }
    public PerfilUsuario perfil() { return perfil; }
    public boolean ativo() { return ativo; }
    public PessoaResumoResponseDto pessoa() { return pessoa; }
}
