package br.com.ifba.academia.planoaluno.repository;

import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PlanoAlunoRepository extends JpaRepository<PlanoAluno, Long> {
    
    boolean existsByAlunoIdAndAtivoTrueAndIdNot(Long alunoId, Long id);

    List<PlanoAluno> findAllByAlunoIdAndAtivoTrue(Long alunoId);
    
    List<PlanoAluno> findByAtivoTrue();

    List<PlanoAluno> findByAtivoTrueAndDataVencimentoBefore(LocalDate dataVencimento);

    Page<PlanoAluno> findByAtivoTrue(Pageable pageable);

    List<PlanoAluno> findAllByAlunoId(Long alunoId);
}
