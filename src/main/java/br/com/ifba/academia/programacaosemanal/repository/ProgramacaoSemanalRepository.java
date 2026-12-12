package br.com.ifba.academia.programacaosemanal.repository;

import br.com.ifba.academia.programacaosemanal.entity.ProgramacaoSemanal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgramacaoSemanalRepository extends JpaRepository<ProgramacaoSemanal, Long> {

    Optional<ProgramacaoSemanal> findByAlunoId(Long alunoId);
}
