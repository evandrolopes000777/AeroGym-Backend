package br.com.ifba.academia.infrastructure.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.com.ifba.academia.exercicio.dto.ExercicioGetResponseDto;
import br.com.ifba.academia.exercicio.dto.ExercicioPostRequestDto;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.fichatreino.dto.FichaTreinoGetResponseDto;
import br.com.ifba.academia.fichatreino.dto.ItemFichaRequestDto;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.pagamento.dto.PagamentoGetResponseDto;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pessoa.dto.PessoaGetResponseDto;
import br.com.ifba.academia.pessoa.dto.PessoaPostRequestDto;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.entity.TipoPessoa;
import br.com.ifba.academia.plano.dto.PlanoGetResponseDto;
import br.com.ifba.academia.plano.dto.PlanoPostRequestDto;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.planoaluno.dto.PlanoAlunoGetResponseDto;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import br.com.ifba.academia.pagamento.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class TesteObjectMapperUtil {
    private final ObjectMapperUtil objectMapperUtil = new ObjectMapperUtil();

    @Test
    void converteTodasAsEntidadesParaDtosDeResposta() {
        Aluno pessoa = new Aluno();
        pessoa.setId(1L);
        pessoa.setNome("Ana");
        pessoa.setCpf("12345678901");
        pessoa.setDataNascimento(LocalDate.of(2000, 1, 1));
        pessoa.setAtivo(true);

        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash-privado");
        usuario.setPerfil(PerfilUsuario.ALUNO);
        usuario.setAtivo(true);
        usuario.setPessoa(pessoa);

        Plano plano = new Plano();
        plano.setId(3L);
        plano.setNome("Mensal");
        plano.setDuracaoDias(30);
        plano.setValor(new BigDecimal("99.90"));
        plano.setAtivo(true);

        Exercicio exercicio = new Exercicio();
        exercicio.setId(4L);
        exercicio.setNome("Agachamento");
        exercicio.setGrupoMuscular("Pernas");
        exercicio.setAtivo(true);

        PlanoAluno planoAluno = new PlanoAluno();
        planoAluno.setId(5L);
        planoAluno.setAluno(pessoa);
        planoAluno.setPlano(plano);
        planoAluno.setDataInicio(LocalDate.of(2026, 1, 1));
        planoAluno.setDataVencimento(LocalDate.of(2026, 1, 31));
        planoAluno.setAtivo(true);

        Pagamento pagamento = new Pagamento();
        pagamento.setId(6L);
        pagamento.setPlanoAluno(planoAluno);
        pagamento.setValor(new BigDecimal("99.90"));
        pagamento.setDataPagamento(LocalDate.of(2026, 1, 1));
        pagamento.setFormaPagamento(FormaPagamento.PIX);
        pagamento.setAtivo(true);

        FichaTreino ficha = new FichaTreino();
        ficha.setId(7L);
        ficha.setDescricao("Treino A");
        ficha.setDataCriacao(LocalDate.of(2026, 1, 1));
        ficha.setAluno(pessoa);
        ficha.setAtivo(true);
        ItemFicha item = new ItemFicha();
        item.setId(8L);
        item.setExercicio(exercicio);
        item.setSeries(3);
        item.setRepeticoes(12);
        item.setCarga(20.0);
        ficha.adicionarItem(item);

        PessoaGetResponseDto pessoaDto = objectMapperUtil.map(pessoa, PessoaGetResponseDto.class);
        assertEquals("Ana", pessoaDto.getNome());
        assertEquals(TipoPessoa.ALUNO, pessoaDto.getTipoPessoa());
        UsuarioGetResponseDto usuarioDto = objectMapperUtil.map(usuario, UsuarioGetResponseDto.class);
        assertEquals("ana@example.com", usuarioDto.getEmail());
        assertEquals("Ana", usuarioDto.getPessoa().getNome());
        assertEquals("Mensal", objectMapperUtil.map(plano, PlanoGetResponseDto.class).getNome());
        assertEquals("Agachamento", objectMapperUtil.map(exercicio, ExercicioGetResponseDto.class).getNome());

        PlanoAlunoGetResponseDto planoAlunoDto = objectMapperUtil.map(planoAluno, PlanoAlunoGetResponseDto.class);
        assertEquals("Ana", planoAlunoDto.getAluno().getNome());
        assertEquals("Mensal", planoAlunoDto.getPlano().getNome());

        PagamentoGetResponseDto pagamentoDto = objectMapperUtil.map(pagamento, PagamentoGetResponseDto.class);
        assertEquals("Ana", pagamentoDto.getAluno().getNome());
        assertEquals("Mensal", pagamentoDto.getPlano().getNome());

        FichaTreinoGetResponseDto fichaDto = objectMapperUtil.map(ficha, FichaTreinoGetResponseDto.class);
        assertEquals("Ana", fichaDto.getAluno().getNome());
        assertNotNull(fichaDto.getItens());
        assertEquals("Agachamento", fichaDto.getItens().get(0).getExercicio().getNome());
        assertEquals(8L, fichaDto.getItens().get(0).getId());

        assertEquals(1, objectMapperUtil.mapAll(List.of(pessoa), PessoaGetResponseDto.class).size());
    }

    @Test
    void converteRequestsSimplesSemReceberIdsDeEntidade() {
        PessoaPostRequestDto pessoaRequest = new PessoaPostRequestDto();
        pessoaRequest.setNome("Ana");
        pessoaRequest.setCpf("12345678901");
        pessoaRequest.setTipoPessoa(TipoPessoa.ALUNO);
        Aluno pessoa = objectMapperUtil.map(pessoaRequest, Aluno.class);
        assertNull(pessoa.getId());
        assertEquals("Ana", pessoa.getNome());

        PlanoPostRequestDto planoRequest = new PlanoPostRequestDto();
        planoRequest.setNome("Mensal");
        planoRequest.setDuracaoDias(30);
        Plano plano = objectMapperUtil.map(planoRequest, Plano.class);
        assertNull(plano.getId());
        assertEquals(30, plano.getDuracaoDias());

        ExercicioPostRequestDto exercicioRequest = new ExercicioPostRequestDto();
        exercicioRequest.setNome("Agachamento");
        exercicioRequest.setGrupoMuscular("Pernas");
        Exercicio exercicio = objectMapperUtil.map(exercicioRequest, Exercicio.class);
        assertNull(exercicio.getId());
        assertEquals("Pernas", exercicio.getGrupoMuscular());

        ItemFichaRequestDto itemRequest = new ItemFichaRequestDto();
        itemRequest.setExercicioId(4L);
        itemRequest.setSeries(3);
        itemRequest.setRepeticoes(12);
        ItemFicha item = objectMapperUtil.map(itemRequest, ItemFicha.class);
        assertNull(item.getId());
        assertEquals(3, item.getSeries());
        assertNull(item.getExercicio());
    }
}
