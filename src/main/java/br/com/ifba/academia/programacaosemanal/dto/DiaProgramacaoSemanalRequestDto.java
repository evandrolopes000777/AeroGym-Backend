package br.com.ifba.academia.programacaosemanal.dto;

import br.com.ifba.academia.programacaosemanal.entity.DiaSemana;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DiaProgramacaoSemanalRequestDto {

    @NotNull(message = "é obrigatório")
    private DiaSemana diaSemana;

    @Valid
    private TreinoProgramacaoSemanalRequestDto treino;
}
