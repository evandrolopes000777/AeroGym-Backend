package br.com.ifba.academia.fichatreino.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Data
public class ItemFichaRequestDto {
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long exercicioId;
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
