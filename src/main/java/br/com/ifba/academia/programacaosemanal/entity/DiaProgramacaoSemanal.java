package br.com.ifba.academia.programacaosemanal.entity;

import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "dias_programacao_semanal", uniqueConstraints = {
    @UniqueConstraint(name = "uk_programacao_dia_semana",
            columnNames = {"programacao_semanal_id", "dia_semana"})
})
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, exclude = "programacaoSemanal")
public class DiaProgramacaoSemanal extends PersistenceEntity {

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "programacao_semanal_id", nullable = false)
    private ProgramacaoSemanal programacaoSemanal;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 10)
    private DiaSemana diaSemana;

    @ManyToOne
    @JoinColumn(name = "ficha_treino_id")
    private FichaTreino fichaTreino;
}
