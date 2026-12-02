package br.com.ifba.academia.fichatreino.dto;

import br.com.ifba.academia.exercicio.dto.ExercicioResumoResponseDto;
import lombok.Data;

@Data
public class ItemFichaResponseDto {
    private Long id;
    private ExercicioResumoResponseDto exercicio;
    private Integer series;
    private Integer repeticoes;
    private Double carga;
}
