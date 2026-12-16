package br.com.ifba.academia.usuario.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.usuario.dto.UsuarioAutenticacaoRequestDto;
import br.com.ifba.academia.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.academia.usuario.dto.UsuarioPutRequestDto;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.CadastroAlunoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import br.com.ifba.academia.usuario.service.RecuperacaoSenhaIService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

class TesteUsuarioRestController {
    @Mock private UsuarioIService usuarioService;
    @Mock private PessoaIService pessoaService;
    @Mock private SessaoAutenticacaoService sessaoAutenticacaoService;
    @Mock private CadastroAlunoService cadastroAlunoService;
    @Mock private RecuperacaoSenhaIService recuperacaoSenhaService;
    private UsuarioRestController controlador;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controlador = new UsuarioRestController(
                usuarioService, pessoaService, sessaoAutenticacaoService, new ObjectMapperUtil(), cadastroAlunoService,
                recuperacaoSenhaService);
    }

    @Test
    void listaUsuariosAtivos() {
        when(usuarioService.findAll()).thenReturn(List.of(usuario(1L, "ana@example.com", "ALUNO")));
        @SuppressWarnings("unchecked")
        List<br.com.ifba.academia.usuario.dto.UsuarioGetResponseDto> resposta = (List<br.com.ifba.academia.usuario.dto.UsuarioGetResponseDto>) controlador
                .findAll(PageRequest.of(0, 20), Map.of(), "Bearer token");
        assertEquals(1, resposta.size());
        assertEquals("ana@example.com", resposta.get(0).email());
        verify(sessaoAutenticacaoService).exigirAdministrador("Bearer token");
    }

    @Test
    void bloqueiaListagemQuandoSessaoNaoEAdministrador() {
        doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED))
                .when(sessaoAutenticacaoService).exigirAdministrador("Bearer invalido");

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> controlador.findAll(PageRequest.of(0, 20), Map.of(), "Bearer invalido"));

        assertEquals(HttpStatus.UNAUTHORIZED, erro.getStatusCode());
    }

    @Test
    void buscaUsuarioPorId() {
        when(usuarioService.findById(1L)).thenReturn(usuario(1L, "admin@example.com", "ADMIN"));
        assertEquals(1L, controlador.findById(1L, "Bearer token").id());
    }

    @Test
    void criaUsuarioEDevolve201() {
        when(pessoaService.findById(8L)).thenReturn(pessoa());
        when(usuarioService.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario valor = invocation.getArgument(0);
            valor.setId(12L);
            return valor;
        });
        UsuarioPostRequestDto requisicao = new UsuarioPostRequestDto();
        requisicao.setEmail("aluno@example.com");
        requisicao.setSenha("senha");
        requisicao.setPerfil(PerfilUsuario.ALUNO);
        requisicao.setPessoaId(8L);
        var resposta = controlador.save(requisicao, "Bearer token");
        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(12L, resposta.getBody().id());
        assertEquals("/api/usuarios/12", resposta.getHeaders().getLocation().toString());
        verify(usuarioService).save(any(Usuario.class));
    }

    @Test
    void rejeitaCadastroSemPessoaVinculada() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> {
                    UsuarioPostRequestDto requisicao = new UsuarioPostRequestDto();
                    requisicao.setEmail("aluno@example.com");
                    requisicao.setSenha("senha");
                    requisicao.setPerfil(PerfilUsuario.ALUNO);
                    controlador.save(requisicao, "Bearer token");
                });

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void atualizaUsuario() {
        Usuario atual = usuario(12L, "antigo", "ALUNO");
        when(usuarioService.findById(12L)).thenReturn(atual);
        when(pessoaService.findById(8L)).thenReturn(pessoa());
        when(usuarioService.update(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UsuarioPutRequestDto requisicao = new UsuarioPutRequestDto();
        requisicao.setEmail("novo@example.com");
        requisicao.setPerfil(PerfilUsuario.ALUNO);
        requisicao.setPessoaId(8L);
        var resposta = controlador.update(12L, requisicao, "Bearer token");
        assertEquals("novo@example.com", resposta.email());
        verify(usuarioService).update(atual);
    }

    @Test
    void desativaUsuarioEDevolve204() {
        doNothing().when(usuarioService).delete(5L);
        var resposta = controlador.delete(5L, "Bearer token");
        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
        verify(usuarioService).delete(5L);
    }

    @Test
    void encerraSessaoEDevolve204() {
        var resposta = controlador.encerrarSessao("Bearer token");
        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
        verify(sessaoAutenticacaoService).revogar("Bearer token");
    }

    @Test
    void autenticaESemIncluirSenhaNaResposta() {
        Usuario administrador = usuario(1L, "admin@aerogym.com", "ADMIN");
        when(usuarioService.autenticar("admin@aerogym.com", "senha")).thenReturn(administrador);
        when(sessaoAutenticacaoService.criar(administrador)).thenReturn("token");
        UsuarioAutenticacaoRequestDto requisicao = new UsuarioAutenticacaoRequestDto();
        requisicao.setEmail("admin@aerogym.com");
        requisicao.setSenha("senha");
        var resposta = controlador.autenticar(requisicao);
        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(PerfilUsuario.ADMIN, resposta.getBody().usuario().perfil());
        assertEquals("token", resposta.getBody().token());
    }

    @Test
    void rejeitaAutenticacaoSemCamposObrigatorios() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> {
                    UsuarioAutenticacaoRequestDto requisicao = new UsuarioAutenticacaoRequestDto();
                    requisicao.setSenha("senha");
                    controlador.autenticar(requisicao);
                });

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void credenciaisInvalidasRetornamNaoAutorizado() {
        when(usuarioService.autenticar("admin@aerogym.com", "incorreta"))
                .thenThrow(new UnauthorizedException("E-mail ou senha inválidos."));

        UnauthorizedException erro = assertThrows(UnauthorizedException.class,
                () -> {
                    UsuarioAutenticacaoRequestDto requisicao = new UsuarioAutenticacaoRequestDto();
                    requisicao.setEmail("admin@aerogym.com");
                    requisicao.setSenha("incorreta");
                    controlador.autenticar(requisicao);
                });

        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    private Usuario usuario(Long id, String email, String perfil) {
        Usuario valor = new Usuario();
        valor.setId(id);
        valor.setEmail(email);
        valor.setSenha("senha-interna");
        valor.setPerfil(PerfilUsuario.valueOf(perfil));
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

