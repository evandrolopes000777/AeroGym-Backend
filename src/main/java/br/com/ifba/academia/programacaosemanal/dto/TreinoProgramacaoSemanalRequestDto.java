package br.com.ifba.academia.programacaosemanal.dto;

import br.com.ifba.academia.fichatreino.dto.ItemFichaRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

@Data
public class TreinoProgramacaoSemanalRequestDto {

    @Positive(message = "deve ser um identificador positivo")
    private Long fichaTreinoId;

    @NotBlank(message = "é obrigatória")
    @Size(max = 200, message = "deve ter no máximo 200 caracteres")
    private String descricao;

    @NotEmpty(message = "inclua ao menos um exercício no treino")
    private List<@NotNull @Valid ItemFichaRequestDto> itens;
}
