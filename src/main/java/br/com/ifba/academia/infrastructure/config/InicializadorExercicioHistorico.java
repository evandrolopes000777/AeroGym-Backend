package br.com.ifba.academia.infrastructure.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class InicializadorExercicioHistorico implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public InicializadorExercicioHistorico(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute("ALTER TABLE itens_ficha ALTER COLUMN exercicio_id DROP NOT NULL");
    }
}
