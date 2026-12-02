package br.com.ifba.academia.plano.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlanoResumoResponseDto {
    private Long id;
    private String nome;
    private Integer duracaoDias;
    private BigDecimal valor;
}
