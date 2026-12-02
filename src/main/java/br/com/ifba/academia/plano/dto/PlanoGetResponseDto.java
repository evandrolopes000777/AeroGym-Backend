package br.com.ifba.academia.plano.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlanoGetResponseDto {
    private Long id;
    private String nome;
    private Integer duracaoDias;
    private BigDecimal valor;
    private Boolean ativo;
}
