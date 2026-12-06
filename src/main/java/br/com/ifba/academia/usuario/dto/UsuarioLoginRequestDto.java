package br.com.ifba.academia.usuario.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class UsuarioLoginRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String login;
    @NotBlank(message = "é obrigatória")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String senha;
}
