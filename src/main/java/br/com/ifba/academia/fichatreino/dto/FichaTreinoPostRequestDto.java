package br.com.ifba.academia.fichatreino.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class FichaTreinoPostRequestDto {
    private String descricao;
    private LocalDate dataCriacao;
    private Long alunoId;
    private List<ItemFichaRequestDto> itens;
}
