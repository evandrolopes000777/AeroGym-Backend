package br.com.ifba.academia.planoaluno.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class PlanoAlunoPostRequestDto {
    private Long alunoId;
    private Long planoId;
    private LocalDate dataInicio;
}
