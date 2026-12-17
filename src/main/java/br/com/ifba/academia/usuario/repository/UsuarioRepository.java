package br.com.ifba.academia.usuario.repository;

import br.com.ifba.academia.usuario.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import jakarta.persistence.LockModeType;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    @EntityGraph(attributePaths = {"pessoa", "perfil"})
    Optional<Usuario> findByEmail(String email);

    @Override
    @EntityGraph(attributePaths = {"pessoa", "perfil"})
    Optional<Usuario> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select usuario from Usuario usuario where usuario.email = :email")
    Optional<Usuario> findByEmailForUpdate(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select usuario from Usuario usuario where usuario.id = :id")
    Optional<Usuario> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"pessoa", "perfil"})
    Optional<Usuario> findByPessoaId(Long pessoaId);
    
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
    
    @EntityGraph(attributePaths = {"pessoa", "perfil"})
    List<Usuario> findByAtivoTrue();

    @EntityGraph(attributePaths = {"pessoa", "perfil"})
    Page<Usuario> findByAtivoTrue(Pageable pageable);
}
