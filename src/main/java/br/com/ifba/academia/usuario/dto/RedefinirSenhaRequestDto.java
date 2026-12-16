package br.com.ifba.academia.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RedefinirSenhaRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String tokenRedefinicao;

    @NotBlank(message = "é obrigatória")
    @Size(min = 5, max = 100, message = "deve ter entre 5 e 100 caracteres")
    private String senha;
}
