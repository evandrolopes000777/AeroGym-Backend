package br.com.ifba.academia.fichatreino.dto;

import java.util.List;
import lombok.Data;

@Data
public class FichaTreinoPutRequestDto {
    private String descricao;
    private List<ItemFichaRequestDto> itens;
}
