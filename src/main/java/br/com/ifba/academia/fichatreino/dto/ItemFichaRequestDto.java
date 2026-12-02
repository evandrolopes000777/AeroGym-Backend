package br.com.ifba.academia.fichatreino.dto;

import lombok.Data;

@Data
public class ItemFichaRequestDto {
    private Long exercicioId;
    private Integer series;
    private Integer repeticoes;
    private Double carga;
}
