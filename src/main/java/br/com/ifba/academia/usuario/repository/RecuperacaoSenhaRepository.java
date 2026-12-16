package br.com.ifba.academia.usuario.repository;

import br.com.ifba.academia.usuario.entity.RecuperacaoSenha;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RecuperacaoSenhaRepository extends JpaRepository<RecuperacaoSenha, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select recuperacao from RecuperacaoSenha recuperacao where recuperacao.usuario.id = :usuarioId")
    Optional<RecuperacaoSenha> findByUsuarioIdForUpdate(@Param("usuarioId") Long usuarioId);

    Optional<RecuperacaoSenha> findByTokenRedefinicaoHash(String tokenRedefinicaoHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select recuperacao from RecuperacaoSenha recuperacao where recuperacao.tokenRedefinicaoHash = :tokenHash")
    Optional<RecuperacaoSenha> findByTokenRedefinicaoHashForUpdate(@Param("tokenHash") String tokenHash);
}
