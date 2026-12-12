package br.com.ifba.academia.programacaosemanal.entity;

import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "programacoes_semanais", uniqueConstraints = {
    @UniqueConstraint(name = "uk_programacao_semanal_aluno", columnNames = "aluno_id")
})
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProgramacaoSemanal extends PersistenceEntity {

    @ManyToOne
    @JoinColumn(name = "aluno_id", nullable = false)
    private Pessoa aluno;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "programacaoSemanal", cascade = CascadeType.ALL,
            fetch = FetchType.EAGER, orphanRemoval = true)
    private List<DiaProgramacaoSemanal> dias = new ArrayList<>();
}
