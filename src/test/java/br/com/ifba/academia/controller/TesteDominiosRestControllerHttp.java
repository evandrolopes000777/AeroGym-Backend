package br.com.ifba.academia.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.ifba.academia.controleacesso.controller.ControleAcessoRestController;
import br.com.ifba.academia.controleacesso.service.ControleAcessoIService;
import br.com.ifba.academia.exercicio.controller.ExercicioRestController;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.service.ExercicioIService;
import br.com.ifba.academia.fichatreino.controller.FichaTreinoRestController;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.service.FichaTreinoIService;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.exception.ApiExceptionHandler;
import br.com.ifba.academia.pagamento.controller.PagamentoRestController;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.pagamento.service.PagamentoIService;
import br.com.ifba.academia.pagamento.service.PagamentoComMatriculaService;
import br.com.ifba.academia.pessoa.controller.PessoaRestController;
import br.com.ifba.academia.pessoa.dto.EnderecoCepResponseDto;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.pessoa.service.ViaCepService;
import br.com.ifba.academia.plano.controller.PlanoRestController;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.plano.service.PlanoIService;
import br.com.ifba.academia.planoaluno.controller.PlanoAlunoRestController;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.service.PlanoAlunoIService;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TesteDominiosRestControllerHttp {
    private static final String TOKEN_ADMIN = "Bearer admin";
    private static final String TOKEN_ALUNO = "Bearer aluno";
    private static final Long ID_PESSOA = 22L;
    private static final Long ID_USUARIO = 7L;

    @Mock private PessoaIService pessoaService;
    @Mock private ViaCepService viaCepService;
    @Mock private PlanoIService planoService;
    @Mock private ExercicioIService exercicioService;
    @Mock private PlanoAlunoIService planoAlunoService;
    @Mock private PagamentoIService pagamentoService;
    @Mock private PagamentoComMatriculaService pagamentoComMatriculaService;
    @Mock private FichaTreinoIService fichaTreinoService;
    @Mock private ControleAcessoIService controleAcessoService;
    @Mock private UsuarioIService usuarioService;
    @Mock private SessaoAutenticacaoService sessaoService;

    private ObjectMapperUtil objectMapperUtil;
    private MockMvc pessoas;
    private MockMvc planos;
    private MockMvc exercicios;
    private MockMvc planosAlunos;
    private MockMvc pagamentos;
    private MockMvc fichas;
    private MockMvc controleAcesso;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapperUtil = new ObjectMapperUtil();
        pessoas = criarMockMvc(new PessoaRestController(pessoaService, objectMapperUtil, sessaoService, viaCepService));
        planos = criarMockMvc(new PlanoRestController(planoService, objectMapperUtil, sessaoService));
        exercicios = criarMockMvc(new ExercicioRestController(exercicioService, objectMapperUtil, sessaoService));
        planosAlunos = criarMockMvc(new PlanoAlunoRestController(
                planoAlunoService, pessoaService, planoService, objectMapperUtil, sessaoService));
        pagamentos = criarMockMvc(new PagamentoRestController(
                pagamentoService, pagamentoComMatriculaService, pessoaService, planoService,
                objectMapperUtil, sessaoService));
        fichas = MockMvcBuilders.standaloneSetup(new FichaTreinoRestController(
                fichaTreinoService, pessoaService, exercicioService, objectMapperUtil, sessaoService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        controleAcesso = MockMvcBuilders.standaloneSetup(new ControleAcessoRestController(
                controleAcessoService, sessaoService)).build();
    }

    private MockMvc criarMockMvc(Object controlador) {
        return MockMvcBuilders.standaloneSetup(controlador)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void listaPessoasIncluiCpfNaResposta() throws Exception {
        when(pessoaService.findAll()).thenReturn(List.of(pessoa(ID_PESSOA)));

        pessoas.perform(get("/api/pessoas").header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana"))
                .andExpect(jsonPath("$[0].cpf").value("12345678901"));
    }

    @Test
    void listaPessoasPaginadasMantendoFiltroPorNome() throws Exception {
        when(pessoaService.findByNome(eq("Ana"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(pessoa(ID_PESSOA)), PageRequest.of(0, 1), 4));

        pessoas.perform(get("/api/pessoas?nome=Ana&page=0&size=1")
                        .header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cpf").value("12345678901"))
                .andExpect(jsonPath("$.totalElements").value(4));
    }

    @Test
    void listaPlanosPaginados() throws Exception {
        when(planoService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(plano()), PageRequest.of(0, 1), 2));

        planos.perform(get("/api/planos?page=0&size=1").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Mensal"))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void listaExerciciosPaginados() throws Exception {
        when(exercicioService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(exercicio()), PageRequest.of(0, 1), 1));

        exercicios.perform(get("/api/exercicios?page=0&size=1").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Agachamento"));
    }

    @Test
    void listaVinculosPaginados() throws Exception {
        PlanoAluno vinculo = new PlanoAluno();
        vinculo.setId(9L);
        vinculo.setAluno(pessoa(ID_PESSOA));
        vinculo.setPlano(plano());
        when(planoAlunoService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(vinculo), PageRequest.of(0, 1), 1));

        planosAlunos.perform(get("/api/planos-alunos?page=0&size=1").header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].aluno.id").value(ID_PESSOA))
                .andExpect(jsonPath("$.content[0].plano.nome").value("Mensal"));
    }

    @Test
    void listaPagamentosPaginadosIncluindoEstornados() throws Exception {
        Pagamento estornado = new Pagamento();
        estornado.setId(10L);
        estornado.setPlanoAluno(matricula(ID_PESSOA));
        estornado.setAtivo(false);
        when(pagamentoService.findAllIncluindoInativos(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(estornado), PageRequest.of(0, 1), 1));

        pagamentos.perform(get("/api/pagamentos?incluirInativos=true&page=0&size=1")
                        .header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].ativo").value(false))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listaFichasPaginadas() throws Exception {
        FichaTreino ficha = new FichaTreino();
        ficha.setId(11L);
        ficha.setDescricao("Treino A");
        ficha.setAluno(pessoa(ID_PESSOA));
        ficha.setAtivo(true);
        when(fichaTreinoService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ficha), PageRequest.of(0, 1), 1));

        fichas.perform(get("/api/fichas-treino?page=0&size=1").header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].descricao").value("Treino A"));
    }

    @Test
    void consultaCepPelaIntegracaoViaCep() throws Exception {
        EnderecoCepResponseDto endereco = new EnderecoCepResponseDto();
        endereco.setCep("01310-100");
        endereco.setLocalidade("São Paulo");
        endereco.setUf("SP");
        when(viaCepService.buscarPorCep("01310-100")).thenReturn(endereco);

        pessoas.perform(get("/api/pessoas/cep/01310-100").header("Authorization", TOKEN_ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localidade").value("São Paulo"))
                .andExpect(jsonPath("$.uf").value("SP"));
    }

    @Test
    void listaPlanosParaSessaoValida() throws Exception {
        when(planoService.findAll()).thenReturn(List.of(plano()));

        planos.perform(get("/api/planos").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Mensal"));
    }

    @Test
    void listaExerciciosParaSessaoValida() throws Exception {
        when(exercicioService.findAll()).thenReturn(List.of(exercicio()));

        exercicios.perform(get("/api/exercicios").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Agachamento"));
    }

    @Test
    void listaPlanosDoProprioAluno() throws Exception {
        prepararAlunoAutenticado();
        PlanoAluno planoAluno = new PlanoAluno();
        planoAluno.setId(9L);
        planoAluno.setAluno(pessoa(ID_PESSOA));
        planoAluno.setPlano(plano());
        when(planoAlunoService.findByAlunoId(ID_PESSOA)).thenReturn(List.of(planoAluno));

        planosAlunos.perform(get("/api/planos-alunos/aluno/22").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].aluno.id").value(ID_PESSOA))
                .andExpect(jsonPath("$[0].plano.nome").value("Mensal"));
    }

    @Test
    void listaPagamentosDoProprioAluno() throws Exception {
        prepararAlunoAutenticado();
        Pagamento pagamento = new Pagamento();
        pagamento.setId(10L);
        pagamento.setPlanoAluno(matricula(ID_PESSOA));
        pagamento.setAtivo(true);
        when(pagamentoService.findByAlunoId(ID_PESSOA)).thenReturn(List.of(pagamento));

        pagamentos.perform(get("/api/pagamentos/aluno/22").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].aluno.id").value(ID_PESSOA))
                .andExpect(jsonPath("$[0].plano.nome").value("Mensal"));
    }

    @Test
    void consultaFichaDoProprioAlunoComExercicioAninhado() throws Exception {
        prepararAlunoAutenticado();
        FichaTreino ficha = new FichaTreino();
        ficha.setId(11L);
        ficha.setDescricao("Treino A");
        ficha.setAluno(pessoa(ID_PESSOA));
        ficha.setAtivo(true);
        ItemFicha item = new ItemFicha();
        item.setId(12L);
        item.setExercicio(exercicio());
        item.setSeries(3);
        ficha.adicionarItem(item);
        when(fichaTreinoService.findById(11L)).thenReturn(ficha);

        fichas.perform(get("/api/fichas-treino/11").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].exercicio.nome").value("Agachamento"));
    }

    @Test
    void consultaControleDeAcessoDoProprioAluno() throws Exception {
        prepararAlunoAutenticado();
        when(controleAcessoService.validarAcesso(ID_PESSOA)).thenReturn("ACESSO LIBERADO");

        controleAcesso.perform(get("/api/controle-acesso/aluno/22").header("Authorization", TOKEN_ALUNO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alunoId").value(ID_PESSOA))
                .andExpect(jsonPath("$.acessoLiberado").value(true));
    }

    @Test
    void criaPessoaEDevolveStatus201() throws Exception {
        when(pessoaService.save(any(Pessoa.class))).thenAnswer(invocation -> {
            Pessoa salva = invocation.getArgument(0);
            salva.setId(ID_PESSOA);
            return salva;
        });

        pessoas.perform(post("/api/pessoas")
                        .header("Authorization", TOKEN_ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana","cpf":"12345678901","dataNascimento":"2000-01-01","tipoPessoa":"ALUNO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID_PESSOA))
                .andExpect(jsonPath("$.cpf").value("12345678901"));
    }

    @Test
    void criaVinculoDePlanoResolvendoIdsDeRelacionamento() throws Exception {
        when(pessoaService.findById(ID_PESSOA)).thenReturn(pessoa(ID_PESSOA));
        when(planoService.findById(3L)).thenReturn(plano());
        when(planoAlunoService.save(any(PlanoAluno.class))).thenAnswer(invocation -> {
            PlanoAluno salvo = invocation.getArgument(0);
            salvo.setId(9L);
            return salvo;
        });

        planosAlunos.perform(post("/api/planos-alunos")
                        .header("Authorization", TOKEN_ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"alunoId":22,"planoId":3,"dataInicio":"2026-01-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aluno.id").value(ID_PESSOA))
                .andExpect(jsonPath("$.plano.nome").value("Mensal"));
    }

    @Test
    void criaFichaAssociandoCadaItemAoLadoProprietarioDaRelacao() throws Exception {
        when(pessoaService.findById(ID_PESSOA)).thenReturn(pessoa(ID_PESSOA));
        when(exercicioService.findById(4L)).thenReturn(exercicio());
        when(fichaTreinoService.save(any(FichaTreino.class))).thenAnswer(invocation -> {
            FichaTreino salva = invocation.getArgument(0);
            salva.setId(13L);
            return salva;
        });

        fichas.perform(post("/api/fichas-treino")
                        .header("Authorization", TOKEN_ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Treino A","alunoId":22,"itens":[{"exercicioId":4,"series":3,"repeticoes":12,"carga":20.0}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(13L))
                .andExpect(jsonPath("$.itens[0].exercicio.nome").value("Agachamento"));

        ArgumentCaptor<FichaTreino> fichaCaptor = ArgumentCaptor.forClass(FichaTreino.class);
        verify(fichaTreinoService).save(fichaCaptor.capture());
        FichaTreino fichaSalva = fichaCaptor.getValue();
        assertSame(fichaSalva, fichaSalva.getItens().get(0).getFichaTreino());
    }

    @Test
    void rejeitaItemDeFichaInvalidoAntesDeAcionarOServico() throws Exception {
        fichas.perform(post("/api/fichas-treino")
                        .header("Authorization", TOKEN_ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descricao":"Treino A","alunoId":22,"itens":[{}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString(
                        "itens[0].exercicioId: é obrigatório")))
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString(
                        "itens[0].series: é obrigatório")));

        verify(fichaTreinoService, never()).save(any(FichaTreino.class));
        verify(pessoaService, never()).findById(ID_PESSOA);
    }

    private void prepararAlunoAutenticado() {
        when(sessaoService.ehAdministrador(TOKEN_ALUNO)).thenReturn(false);
        when(sessaoService.obterUsuarioId(TOKEN_ALUNO)).thenReturn(ID_USUARIO);
        Usuario usuario = new Usuario();
        usuario.setId(ID_USUARIO);
        usuario.setPessoa(pessoa(ID_PESSOA));
        when(usuarioService.findById(ID_USUARIO)).thenReturn(usuario);
    }

    private Aluno pessoa(Long id) {
        Aluno pessoa = new Aluno();
        pessoa.setId(id);
        pessoa.setNome("Ana");
        pessoa.setCpf("12345678901");
        pessoa.setAtivo(true);
        return pessoa;
    }

    private PlanoAluno matricula(Long alunoId) {
        PlanoAluno matricula = new PlanoAluno();
        matricula.setId(15L);
        matricula.setAluno(pessoa(alunoId));
        matricula.setPlano(plano());
        matricula.setDataInicio(java.time.LocalDate.of(2026, 1, 1));
        matricula.setDataVencimento(java.time.LocalDate.of(2026, 1, 31));
        matricula.setAtivo(true);
        return matricula;
    }

    private Plano plano() {
        Plano plano = new Plano();
        plano.setId(3L);
        plano.setNome("Mensal");
        plano.setDuracaoDias(30);
        plano.setAtivo(true);
        return plano;
    }

    private Exercicio exercicio() {
        Exercicio exercicio = new Exercicio();
        exercicio.setId(4L);
        exercicio.setNome("Agachamento");
        exercicio.setGrupoMuscular("Pernas");
        exercicio.setAtivo(true);
        return exercicio;
    }
}
