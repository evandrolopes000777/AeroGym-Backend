package br.com.ifba.academia.usuario.controller;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.academia.usuario.dto.CadastroAlunoRequestDto;
import br.com.ifba.academia.usuario.dto.UsuarioAutenticacaoRequestDto;
import br.com.ifba.academia.usuario.dto.UsuarioAutenticacaoResponseDto;
import br.com.ifba.academia.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.academia.usuario.dto.UsuarioPutRequestDto;
import br.com.ifba.academia.usuario.dto.SolicitarRecuperacaoSenhaRequestDto;
import br.com.ifba.academia.usuario.dto.ValidarCodigoRecuperacaoSenhaRequestDto;
import br.com.ifba.academia.usuario.dto.RedefinirSenhaRequestDto;
import br.com.ifba.academia.usuario.dto.TokenRecuperacaoSenhaResponseDto;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.entity.Perfil;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.CadastroAlunoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import br.com.ifba.academia.usuario.service.RecuperacaoSenhaIService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {
    private final UsuarioIService usuarioService;
    private final PessoaIService pessoaService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;
    private final CadastroAlunoService cadastroAlunoService;
    private final RecuperacaoSenhaIService recuperacaoSenhaService;

    @Autowired
    public UsuarioRestController(UsuarioIService usuarioService, PessoaIService pessoaService,
            SessaoAutenticacaoService sessaoAutenticacaoService, ObjectMapperUtil objectMapperUtil,
            CadastroAlunoService cadastroAlunoService, RecuperacaoSenhaIService recuperacaoSenhaService) {
        this.usuarioService = usuarioService;
        this.pessoaService = pessoaService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
        this.cadastroAlunoService = cadastroAlunoService;
        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros) {
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<Usuario> usuarios = usuarioService.findAll(pageable);
            return usuarios.map(this::mapearUsuario);
        }
        return usuarioService.findAll().stream().map(this::mapearUsuario).toList();
    }

    @GetMapping("/{id}")
    public UsuarioGetResponseDto findById(@PathVariable Long id) {
        return mapearUsuario(usuarioService.findById(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioGetResponseDto> save(@Valid @RequestBody UsuarioPostRequestDto requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(requisicao.getEmail());
        usuario.setSenha(requisicao.getSenha());
        usuario.setPerfil(new Perfil(requisicao.getPerfil()));
        associarPessoa(requisicao.getPessoaId(), usuario);
        Usuario salvo = usuarioService.save(usuario);
        return ResponseEntity.created(URI.create("/api/usuarios/" + salvo.getId()))
                .body(mapearUsuario(salvo));
    }

    @PostMapping("/alunos")
    public ResponseEntity<UsuarioGetResponseDto> cadastrarAluno(
            @Valid @RequestBody CadastroAlunoRequestDto requisicao) {
        Usuario salvo = cadastroAlunoService.cadastrar(requisicao);
        return ResponseEntity.created(URI.create("/api/usuarios/" + salvo.getId()))
                .body(mapearUsuario(salvo));
    }

    @PutMapping("/{id}")
    public UsuarioGetResponseDto update(@PathVariable Long id, @Valid @RequestBody UsuarioPutRequestDto requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setEmail(requisicao.getEmail());
        usuario.setPerfil(new Perfil(requisicao.getPerfil()));
        if (requisicao.getSenha() != null && !requisicao.getSenha().isBlank()) {
            usuario.setSenha(requisicao.getSenha());
        }
        if (requisicao.getPessoaId() != null) {
            associarPessoa(requisicao.getPessoaId(), usuario);
        }
        Usuario atualizado = usuarioService.update(usuario);
        return mapearUsuario(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/aluno")
    public ResponseEntity<Void> desativarAluno(@PathVariable Long id) {
        usuarioService.desativarAluno(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/sessao")
    public ResponseEntity<Void> encerrarSessao() {
        sessaoAutenticacaoService.revogarSessaoAtual();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/autenticar")
    public ResponseEntity<UsuarioAutenticacaoResponseDto> autenticar(
            @Valid @RequestBody UsuarioAutenticacaoRequestDto requisicao) {
        if (requisicao == null || requisicao.getEmail() == null || requisicao.getSenha() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe e-mail e senha.");
        }
        Usuario usuario = usuarioService.autenticar(requisicao.getEmail(), requisicao.getSenha());
        UsuarioGetResponseDto resposta = mapearUsuario(usuario);
        return ResponseEntity.ok(new UsuarioAutenticacaoResponseDto(resposta, sessaoAutenticacaoService.criar(usuario)));
    }

    @PostMapping("/recuperacao-senha/solicitar")
    public ResponseEntity<Void> solicitarRecuperacaoSenha(
            @Valid @RequestBody SolicitarRecuperacaoSenhaRequestDto requisicao) {
        recuperacaoSenhaService.solicitarCodigo(requisicao.getEmail());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/recuperacao-senha/validar")
    public TokenRecuperacaoSenhaResponseDto validarCodigoRecuperacaoSenha(
            @Valid @RequestBody ValidarCodigoRecuperacaoSenhaRequestDto requisicao) {
        String token = recuperacaoSenhaService.validarCodigo(requisicao.getEmail(), requisicao.getCodigo());
        return new TokenRecuperacaoSenhaResponseDto(token);
    }

    @PostMapping("/recuperacao-senha/redefinir")
    public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequestDto requisicao) {
        recuperacaoSenhaService.redefinirSenha(requisicao.getTokenRedefinicao(), requisicao.getSenha());
        return ResponseEntity.noContent().build();
    }

    private UsuarioGetResponseDto mapearUsuario(Usuario usuario) {
        UsuarioGetResponseDto resposta = new UsuarioGetResponseDto();
        resposta.setId(usuario.getId());
        resposta.setEmail(usuario.getEmail());
        resposta.setPerfil(usuario.getPerfil() == null ? null : usuario.getPerfil().getNome());
        resposta.setAtivo(Boolean.TRUE.equals(usuario.getAtivo()));
        resposta.setPessoa(objectMapperUtil.map(usuario.getPessoa(), PessoaResumoResponseDto.class));
        return resposta;
    }

    private void associarPessoa(Long pessoaId, Usuario usuario) {
        if (pessoaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pessoaId é obrigatório.");
        }
        Pessoa pessoa = pessoaService.findById(pessoaId);
        usuario.setPessoa(pessoa);
    }

}
