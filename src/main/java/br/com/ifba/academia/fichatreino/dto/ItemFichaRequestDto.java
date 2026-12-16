package br.com.ifba.academia.fichatreino.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Data
public class ItemFichaRequestDto {
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long exercicioId;
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String nomeExercicio;
    @Size(max = 50, message = "deve ter no máximo 50 caracteres")
    private String grupoMuscularExercicio;
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser maior que zero")
    private Integer series;
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser maior que zero")
    private Integer repeticoes;
    @NotNull(message = "é obrigatória")
    @PositiveOrZero(message = "não pode ser negativa")
    private Double carga;
}
