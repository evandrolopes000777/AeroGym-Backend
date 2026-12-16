package br.com.ifba.academia.fichatreino.repository;

import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

@Repository
public interface FichaTreinoRepository extends JpaRepository<FichaTreino, Long> {
    
    @EntityGraph(attributePaths = {"aluno", "itens", "itens.exercicio"})
    List<FichaTreino> findByAtivoTrue();

    @EntityGraph(attributePaths = {"aluno", "itens", "itens.exercicio"})
    Page<FichaTreino> findByAtivoTrue(Pageable pageable);
    
    @EntityGraph(attributePaths = {"aluno", "itens", "itens.exercicio"})
    List<FichaTreino> findByAlunoIdAndAtivoTrue(Long alunoId);
    
    @EntityGraph(attributePaths = {"aluno", "itens", "itens.exercicio"})
    Optional<FichaTreino> findTopByAlunoIdAndAtivoTrueOrderByDataCriacaoDesc(Long alunoId);

    @EntityGraph(attributePaths = {"aluno", "itens", "itens.exercicio"})
    Optional<FichaTreino> findById(Long id);
}
