package br.com.ifba.academia.pagamento.repository;

import br.com.ifba.academia.pagamento.entity.Pagamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    
    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    List<Pagamento> findByPlanoAluno_Aluno_IdAndAtivoTrue(Long alunoId);

    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    List<Pagamento> findByPlanoAluno_Aluno_Id(Long alunoId);
    
    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    List<Pagamento> findByAtivoTrue();

    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    Page<Pagamento> findByAtivoTrue(Pageable pageable);

    boolean existsByPlanoAlunoId(Long planoAlunoId);

    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    List<Pagamento> findByPlanoAlunoIdAndAtivoTrue(Long planoAlunoId);

    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    java.util.Optional<Pagamento> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    List<Pagamento> findAll();

    @Override
    @EntityGraph(attributePaths = {"planoAluno", "planoAluno.aluno", "planoAluno.plano"})
    Page<Pagamento> findAll(Pageable pageable);
}
