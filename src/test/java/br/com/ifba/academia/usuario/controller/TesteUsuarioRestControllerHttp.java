package br.com.ifba.academia.usuario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.infrastructure.exception.ApiExceptionHandler;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.CadastroAlunoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.server.ResponseStatusException;

class TesteUsuarioRestControllerHttp {
    @Mock private UsuarioIService usuarioService;
    @Mock private PessoaIService pessoaService;
    @Mock private SessaoAutenticacaoService sessaoAutenticacaoService;
    @Mock private CadastroAlunoService cadastroAlunoService;
    private MockMvc requisicoes;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        UsuarioRestController controlador = new UsuarioRestController(
                usuarioService, pessoaService, sessaoAutenticacaoService, new ObjectMapperUtil(), cadastroAlunoService);
        requisicoes = MockMvcBuilders.standaloneSetup(controlador)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void getListaUsuariosRetorna200() throws Exception {
        when(usuarioService.findAll()).thenReturn(List.of(usuario(1L, "ana")));

        requisicoes.perform(get("/api/usuarios").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"login\":\"ana\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("senha"))));
    }

    @Test
    void getListaUsuariosPaginadaRetornaContentEMetadados() throws Exception {
        when(usuarioService.findAll(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(usuario(1L, "ana")), PageRequest.of(0, 1), 3));

        requisicoes.perform(get("/api/usuarios?page=0&size=1").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                        "$.content[0].login").value("ana"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                        "$.totalElements").value(3))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                        "$.size").value(1));
    }

    @Test
    void getPorIdRetorna200() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(usuario(1L, "ana"));

        requisicoes.perform(get("/api/usuarios/1").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"id\":1")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"login\":\"ana\"")));
    }

    @Test
    void postCriaUsuarioCom201ELocation() throws Exception {
        when(pessoaService.findById(8L)).thenReturn(pessoa());
        when(usuarioService.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario salvo = invocation.getArgument(0);
            salvo.setId(12L);
            return salvo;
        });

        requisicoes.perform(post("/api/usuarios")
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content("""
                                {"login":"aluno","senha":"senha","perfil":"ALUNO","pessoaId":8}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/usuarios/12"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"login\":\"aluno\"")));
    }

    @Test
    void postSemPessoaRetorna400() throws Exception {
        requisicoes.perform(post("/api/usuarios")
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content("""
                                {"login":"aluno","senha":"senha","perfil":"ALUNO"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("pessoaId: é obrigatório")));
        verify(usuarioService, never()).save(any(Usuario.class));
        verify(pessoaService, never()).findById(8L);
    }

    @Test
    void postInvalidoListaTodosOsCamposEImpedeChamadaAoService() throws Exception {
        requisicoes.perform(post("/api/usuarios")
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("login: é obrigatório")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("senha: é obrigatória")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("perfil: é obrigatório")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("pessoaId: é obrigatório")));

        verify(usuarioService, never()).save(any(Usuario.class));
        verify(pessoaService, never()).findById(8L);
    }

    @Test
    void putAtualizaRegistroERetorna200() throws Exception {
        Usuario existente = usuario(12L, "antigo");
        when(usuarioService.findById(12L)).thenReturn(existente);
        when(pessoaService.findById(8L)).thenReturn(pessoa());
        when(usuarioService.update(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        requisicoes.perform(put("/api/usuarios/12")
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content("""
                                {"login":"novo","perfil":"ALUNO","pessoaId":8}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"login\":\"novo\"")));
        verify(usuarioService).update(existente);
    }

    @Test
    void putIdInexistenteRetorna404() throws Exception {
        when(usuarioService.findById(99L)).thenThrow(new ResourceNotFoundException("Usuario nao encontrado"));

        requisicoes.perform(put("/api/usuarios/99")
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content("""
                                {"login":"novo","perfil":"ALUNO"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario nao encontrado")));
    }

    @Test
    void deleteDesativaRegistroERetorna204() throws Exception {
        doNothing().when(usuarioService).delete(5L);

        requisicoes.perform(delete("/api/usuarios/5").header("Authorization", "Bearer token"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(usuarioService).delete(5L);
    }

    @Test
    void deleteIdInexistenteRetorna404() throws Exception {
        doThrow(new ResourceNotFoundException("Usuario nao encontrado")).when(usuarioService).delete(99L);

        requisicoes.perform(delete("/api/usuarios/99").header("Authorization", "Bearer token"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario nao encontrado")));
    }

    @Test
    void rotaProtegidaSemAdministradorRetorna401() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária."))
                .when(sessaoAutenticacaoService).exigirAdministrador("Bearer invalido");

        requisicoes.perform(get("/api/usuarios").header("Authorization", "Bearer invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Autenticação necessária")));
    }

    @Test
    void getIdInexistenteRetorna404() throws Exception {
        when(usuarioService.findById(99L)).thenThrow(new ResourceNotFoundException("Usuario nao encontrado"));

        requisicoes.perform(get("/api/usuarios/99").header("Authorization", "Bearer token"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario nao encontrado")));
    }

    private Usuario usuario(Long id, String login) {
        Usuario valor = new Usuario();
        valor.setId(id);
        valor.setLogin(login);
        valor.setSenha("senha-interna");
        valor.setPerfil(PerfilUsuario.ALUNO);
        valor.setAtivo(true);
        valor.setPessoa(pessoa());
        return valor;
    }

    private Pessoa pessoa() {
        Pessoa valor = new Aluno();
        valor.setId(8L);
        valor.setNome("Ana Souza");
        return valor;
    }
}
