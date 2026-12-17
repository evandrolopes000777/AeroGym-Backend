package br.com.ifba.academia.usuario.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

@Data
public class UsuarioPutRequestDto {
    @NotBlank(message = "é obrigatório")
    @Email(message = "deve ter um formato válido")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String email;
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String senha;
    @NotBlank(message = "é obrigatório")
    @Pattern(regexp = "ADMIN|ALUNO", message = "deve ser ADMIN ou ALUNO")
    private String perfil;
    @Positive(message = "deve ser um identificador positivo")
    private Long pessoaId;
}
