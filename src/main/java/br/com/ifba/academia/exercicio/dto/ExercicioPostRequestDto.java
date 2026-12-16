package br.com.ifba.academia.exercicio.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class ExercicioPostRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String nome;
    @Size(max = 50, message = "deve ter no máximo 50 caracteres")
    private String grupoMuscular;
}
