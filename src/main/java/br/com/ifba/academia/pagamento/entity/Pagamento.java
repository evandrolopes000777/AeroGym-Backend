package br.com.ifba.academia.pagamento.entity;

import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.plano.entity.Plano;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pagamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pagamento extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "plano_aluno_id", nullable = false)
    private PlanoAluno planoAluno;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_pagamento", nullable = false)
    private LocalDate dataPagamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Transient
    public br.com.ifba.academia.pessoa.entity.Aluno getAluno() {
        return planoAluno == null ? null : planoAluno.getAluno();
    }

    @Transient
    public br.com.ifba.academia.plano.entity.Plano getPlano() {
        return planoAluno == null ? null : planoAluno.getPlano();
    }
}
