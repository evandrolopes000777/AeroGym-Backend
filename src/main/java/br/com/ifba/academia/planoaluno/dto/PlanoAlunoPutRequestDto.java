package br.com.ifba.academia.planoaluno.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class PlanoAlunoPutRequestDto {
    private Long alunoId;
    private Long planoId;
    private LocalDate dataInicio;
    private LocalDate dataVencimento;
    private Boolean ativo;
}
