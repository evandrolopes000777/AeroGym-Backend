package br.com.ifba.academia.fichatreino.repository;

import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemFichaRepository extends JpaRepository<ItemFicha, Long> {

    @Query("select item from ItemFicha item where item.exercicio.id = :exercicioId")
    List<ItemFicha> buscarTodosPorExercicioId(@Param("exercicioId") Long exercicioId);
}
