package br.com.ifba.academia.programacaosemanal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

@Data
public class ProgramacaoSemanalPutRequestDto {

    @NotNull(message = "é obrigatório")
    @Size(min = 7, max = 7, message = "deve informar os sete dias da semana")
    private List<@NotNull @Valid DiaProgramacaoSemanalRequestDto> dias;
}
