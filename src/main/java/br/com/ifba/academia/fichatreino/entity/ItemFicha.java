package br.com.ifba.academia.fichatreino.entity;

import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "itens_ficha")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemFicha extends PersistenceEntity {

    @ManyToOne
    @JoinColumn(name = "ficha_treino_id", nullable = false)
    private FichaTreino fichaTreino;

    @ManyToOne
    @JoinColumn(name = "exercicio_id")
    private Exercicio exercicio;

    @Column(name = "exercicio_id_historico")
    private Long exercicioIdHistorico;

    @Column(name = "nome_exercicio_snapshot", length = 100)
    private String nomeExercicioSnapshot;

    @Column(name = "grupo_muscular_exercicio_snapshot", length = 50)
    private String grupoMuscularExercicioSnapshot;

    @Column(name = "series", nullable = false)
    private Integer series;

    @Column(name = "repeticoes", nullable = false)
    private Integer repeticoes;

    @Column(name = "carga", nullable = false)
    private Double carga;

    public Exercicio getExercicio() {
        if (exercicioIdHistorico == null && nomeExercicioSnapshot == null
                && grupoMuscularExercicioSnapshot == null) {
            return exercicio;
        }

        Exercicio resumo = new Exercicio();
        resumo.setId(getExercicioIdHistorico());
        resumo.setNome(getNomeExercicioHistorico());
        resumo.setGrupoMuscular(getGrupoMuscularExercicioHistorico());
        resumo.setAtivo(exercicio != null && Boolean.TRUE.equals(exercicio.getAtivo()));
        return resumo;
    }

    public void setExercicio(Exercicio exercicio) {
        this.exercicio = exercicio;
        if (exercicio != null) {
            this.exercicioIdHistorico = exercicio.getId();
            if (nomeExercicioSnapshot == null) {
                nomeExercicioSnapshot = exercicio.getNome();
            }
            if (grupoMuscularExercicioSnapshot == null) {
                grupoMuscularExercicioSnapshot = exercicio.getGrupoMuscular();
            }
        }
    }

    @Transient
    public Exercicio getExercicioAssociado() {
        return exercicio;
    }

    @Transient
    public Long getExercicioIdHistorico() {
        if (exercicioIdHistorico != null) {
            return exercicioIdHistorico;
        }
        return exercicio == null ? null : exercicio.getId();
    }

    @Transient
    public String getNomeExercicioHistorico() {
        if (nomeExercicioSnapshot != null) {
            return nomeExercicioSnapshot;
        }
        return exercicio == null ? null : exercicio.getNome();
    }

    @Transient
    public String getGrupoMuscularExercicioHistorico() {
        if (grupoMuscularExercicioSnapshot != null) {
            return grupoMuscularExercicioSnapshot;
        }
        return exercicio == null ? null : exercicio.getGrupoMuscular();
    }

    public void definirExercicioHistorico(Long id, String nome, String grupoMuscular) {
        exercicio = null;
        exercicioIdHistorico = id;
        nomeExercicioSnapshot = nome;
        grupoMuscularExercicioSnapshot = grupoMuscular;
    }

    public void desvincularExercicioPreservandoHistorico() {
        if (exercicio == null) {
            return;
        }
        exercicioIdHistorico = exercicio.getId();
        if (nomeExercicioSnapshot == null) {
            nomeExercicioSnapshot = exercicio.getNome();
        }
        if (grupoMuscularExercicioSnapshot == null) {
            grupoMuscularExercicioSnapshot = exercicio.getGrupoMuscular();
        }
        exercicio = null;
    }

    public void copiarSnapshotHistoricoDe(ItemFicha origem) {
        if (origem == null) {
            return;
        }
        definirExercicioHistorico(origem.getExercicioIdHistorico(), origem.getNomeExercicioHistorico(),
                origem.getGrupoMuscularExercicioHistorico());
    }
}
