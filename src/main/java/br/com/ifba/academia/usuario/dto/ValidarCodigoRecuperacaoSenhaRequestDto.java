package br.com.ifba.academia.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ValidarCodigoRecuperacaoSenhaRequestDto {
    @NotBlank(message = "é obrigatório")
    @Email(message = "deve ter um formato válido")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String email;

    @NotBlank(message = "é obrigatório")
    @Pattern(regexp = "\\d{6}", message = "deve conter seis dígitos")
    private String codigo;
}
