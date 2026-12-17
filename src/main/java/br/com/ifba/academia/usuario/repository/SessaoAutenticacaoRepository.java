package br.com.ifba.academia.usuario.repository;

import br.com.ifba.academia.usuario.entity.SessaoAutenticacao;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;

@Repository
public interface SessaoAutenticacaoRepository extends JpaRepository<SessaoAutenticacao, Long> {
    @EntityGraph(attributePaths = {"usuario", "usuario.pessoa", "usuario.perfil"})
    Optional<SessaoAutenticacao> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteByUsuarioId(Long usuarioId);
}
