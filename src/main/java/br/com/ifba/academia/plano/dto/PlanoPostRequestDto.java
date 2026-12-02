package br.com.ifba.academia.plano.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlanoPostRequestDto {
    private String nome;
    private Integer duracaoDias;
    private BigDecimal valor;
}
