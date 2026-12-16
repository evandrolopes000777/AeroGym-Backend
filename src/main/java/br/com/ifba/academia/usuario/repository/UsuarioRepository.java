package br.com.ifba.academia.usuario.repository;

import br.com.ifba.academia.usuario.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    @EntityGraph(attributePaths = {"pessoa"})
    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByPessoaId(Long pessoaId);
    
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
    
    List<Usuario> findByAtivoTrue();

    Page<Usuario> findByAtivoTrue(Pageable pageable);
}
