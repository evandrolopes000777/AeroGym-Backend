package br.com.ifba.academia.infrastructure.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class TesteInicializadorIndiceMatriculaAtiva {
    @Mock private JdbcTemplate jdbcTemplate;
    @InjectMocks private InicializadorIndiceMatriculaAtiva inicializador;

    @Test
    void criaIndiceQuandoNaoHaMatriculasAtivasDuplicadas() throws Exception {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(0L);

        inicializador.run(new DefaultApplicationArguments());

        verify(jdbcTemplate).execute("CREATE UNIQUE INDEX IF NOT EXISTS uk_planos_alunos_ativo "
                + "ON planos_alunos (aluno_id) WHERE ativo = true");
    }

    @Test
    void naoFalhaNemCriaIndiceEnquantoExistemDuplicatas() throws Exception {
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(1L);

        inicializador.run(new DefaultApplicationArguments());

        verify(jdbcTemplate, never()).execute(anyString());
    }
}
