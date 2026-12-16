package br.com.ifba.academia.usuario.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class UsuarioAutenticacaoRequestDto {
    @NotBlank(message = "é obrigatório")
    @Email(message = "deve ter um formato válido")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String email;
    @NotBlank(message = "é obrigatória")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String senha;
}
