package br.com.ifba.academia.usuario.entity;

import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "recuperacoes_senha")
@Getter
@Setter
@NoArgsConstructor
public class RecuperacaoSenha extends PersistenceEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "codigo_hash", length = 60)
    private String codigoHash;

    @Column(name = "solicitado_em", nullable = false)
    private Instant solicitadoEm;

    @Column(name = "codigo_expira_em", nullable = false)
    private Instant codigoExpiraEm;

    @Column(name = "tentativas", nullable = false)
    private int tentativas;

    @Column(name = "token_redefinicao_hash", unique = true, length = 64)
    private String tokenRedefinicaoHash;

    @Column(name = "token_expira_em")
    private Instant tokenExpiraEm;
}
