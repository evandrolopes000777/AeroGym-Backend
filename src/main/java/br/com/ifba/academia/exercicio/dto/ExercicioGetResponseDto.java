package br.com.ifba.academia.exercicio.dto;

import lombok.Data;

@Data
public class ExercicioGetResponseDto {
    private Long id;
    private String nome;
    private String grupoMuscular;
    private Boolean ativo;
}
