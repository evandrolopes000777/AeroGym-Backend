package br.com.ifba.academia.usuario.dto;

import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

@Data
public class UsuarioPutRequestDto {
    @NotBlank(message = "é obrigatório")
    @Email(message = "deve ter um formato válido")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String email;
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String senha;
    @NotNull(message = "é obrigatório")
    private PerfilUsuario perfil;
    @Positive(message = "deve ser um identificador positivo")
    private Long pessoaId;
}
