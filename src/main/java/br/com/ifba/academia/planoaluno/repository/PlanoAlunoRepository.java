package br.com.ifba.academia.planoaluno.repository;

import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlanoAlunoRepository extends JpaRepository<PlanoAluno, Long> {
    
    Optional<PlanoAluno> findByAlunoIdAndAtivoTrue(Long alunoId);

    boolean existsByAlunoIdAndAtivoTrueAndIdNot(Long alunoId, Long id);

    List<PlanoAluno> findAllByAlunoIdAndAtivoTrue(Long alunoId);
    
    List<PlanoAluno> findByAtivoTrue();

    Page<PlanoAluno> findByAtivoTrue(Pageable pageable);

    List<PlanoAluno> findAllByAlunoId(Long alunoId);
}
