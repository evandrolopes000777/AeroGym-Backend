package br.com.ifba.academia.programacaosemanal.dto;

import br.com.ifba.academia.fichatreino.dto.FichaTreinoGetResponseDto;
import br.com.ifba.academia.programacaosemanal.entity.DiaSemana;
import lombok.Data;

@Data
public class DiaProgramacaoSemanalGetResponseDto {

    private DiaSemana diaSemana;
    private Long fichaTreinoId;
    private FichaTreinoGetResponseDto treino;
}
