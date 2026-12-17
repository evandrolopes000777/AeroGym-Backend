package br.com.ifba.academia.usuario.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import lombok.Data;

@Data
public class UsuarioGetResponseDto {
    private Long id;
    private String email;
    private String perfil;
    private boolean ativo;
    private PessoaResumoResponseDto pessoa;

    public Long id() { return id; }
    public String email() { return email; }
    public String perfil() { return perfil; }
    public boolean ativo() { return ativo; }
    public PessoaResumoResponseDto pessoa() { return pessoa; }
}
