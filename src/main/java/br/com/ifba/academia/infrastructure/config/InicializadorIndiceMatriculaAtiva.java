package br.com.ifba.academia.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class InicializadorIndiceMatriculaAtiva implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(InicializadorIndiceMatriculaAtiva.class);
    private static final String CRIAR_INDICE = "CREATE UNIQUE INDEX IF NOT EXISTS uk_planos_alunos_ativo "
            + "ON planos_alunos (aluno_id) WHERE ativo = true";

    private final JdbcTemplate jdbcTemplate;

    public InicializadorIndiceMatriculaAtiva(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long gruposDuplicados = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM (SELECT aluno_id FROM planos_alunos WHERE ativo = true "
                        + "GROUP BY aluno_id HAVING COUNT(*) > 1) duplicadas",
                Long.class);
        if (gruposDuplicados != null && gruposDuplicados > 0) {
            LOGGER.warn("Índice de matrícula ativa não criado: {} aluno(s) têm registros ativos duplicados. "
                    + "Resolva os registros para habilitar a restrição do banco.", gruposDuplicados);
            return;
        }

        try {
            jdbcTemplate.execute(CRIAR_INDICE);
        } catch (DataIntegrityViolationException excecao) {
            LOGGER.warn("Índice de matrícula ativa não criado por uma inconsistência concorrente. "
                    + "As operações de matrícula continuam protegidas pela validação do serviço.");
        }
    }
}
