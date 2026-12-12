package br.com.ifba.academia.programacaosemanal.dto;

import java.util.List;
import lombok.Data;

@Data
public class ProgramacaoSemanalGetResponseDto {

    private Long alunoId;
    private boolean configurada;
    private List<DiaProgramacaoSemanalGetResponseDto> dias;
}
