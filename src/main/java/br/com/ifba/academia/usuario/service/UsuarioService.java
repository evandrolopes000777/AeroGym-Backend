package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UsuarioIService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private SessaoAutenticacaoService sessaoAutenticacaoService;

    @Autowired
    private PasswordEncoder codificadorSenha;

    @Override
    @Transactional
    public Usuario save(Usuario usuario) {
        if (usuario == null) throw new BusinessException("Os dados do usuario nao podem ser nulos");
        if (usuario.getId() != null) throw new BusinessException("O ID do usuario deve ser nulo");
        if (usuario.getLogin() == null || usuario.getLogin().isBlank()) throw new BusinessException("O campo login e obrigatorio");
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) throw new BusinessException("O campo senha e obrigatorio");
        if (!perfilValido(usuario.getPerfil())) throw new BusinessException("O perfil deve ser ADMIN ou ALUNO");
        if (usuario.getPessoa() == null || usuario.getPessoa().getId() == null) throw new BusinessException("O usuario deve estar vinculado a uma pessoa previamente cadastrada");
        if (!Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) throw new BusinessException("Não é possível criar usuário para uma pessoa inativa.");
        if (usuarioRepository.existsByLogin(usuario.getLogin())) throw new ConflictException("Ja existe um usuario cadastrado com este login");

        usuario.setSenha(codificadorSenha.encode(usuario.getSenha()));
        usuario.setAtivo(true);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario update(Usuario usuario) {
        if (usuario == null) throw new BusinessException("Os dados do usuario nao podem ser nulos");
        if (usuario.getId() == null) throw new BusinessException("O ID e obrigatorio para atualizar o usuario");
        if (!usuarioRepository.existsById(usuario.getId())) throw new ResourceNotFoundException("Usuario nao encontrado");
        if (usuario.getLogin() == null || usuario.getLogin().isBlank()) throw new BusinessException("O campo login e obrigatorio");
        if (usuarioRepository.existsByLoginAndIdNot(usuario.getLogin(), usuario.getId())) {
            throw new ConflictException("Ja existe um usuario cadastrado com este login");
        }
        if (!perfilValido(usuario.getPerfil())) throw new BusinessException("O perfil deve ser ADMIN ou ALUNO");
        if (usuario.getPessoa() == null || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) {
            throw new BusinessException("Não é possível associar usuário a uma pessoa inativa.");
        }
        if (usuario.getSenha() != null && !usuario.getSenha().isBlank() && !usuario.getSenha().startsWith("$2")) {
            usuario.setSenha(codificadorSenha.encode(usuario.getSenha()));
        }
        Usuario atualizado = usuarioRepository.save(usuario);
        sessaoAutenticacaoService.revogarTodasDoUsuario(usuario.getId());
        return atualizado;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) throw new BusinessException("O ID nao pode ser nulo para remocao");
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        if (!Boolean.TRUE.equals(usuario.getAtivo())) throw new BusinessException("Este usuario ja consta como desativado no sistema");
        if ("ALUNO".equalsIgnoreCase(usuario.getPerfil()) && usuario.getPessoa() != null) {
            usuario.getPessoa().setAtivo(false);
            pessoaRepository.save(usuario.getPessoa());
        }
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
        sessaoAutenticacaoService.revogarTodasDoUsuario(usuario.getId());
    }

    @Override
    @Transactional
    public void desativarAluno(Long id) {
        if (id == null) throw new BusinessException("O ID do aluno é obrigatório.");
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        if (!"ALUNO".equalsIgnoreCase(usuario.getPerfil())) {
            throw new BusinessException("A operação de desativação conjunta só aceita contas de aluno.");
        }
        delete(id);
    }

    @Override
    public Usuario findById(Long id) {
        if (id == null) throw new BusinessException("O ID nao pode ser nulo");
        return usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
    }

    @Override
    public List<Usuario> findAll() {
        return usuarioRepository.findByAtivoTrue();
    }

    @Override
    public Page<Usuario> findAll(Pageable pageable) {
        return usuarioRepository.findByAtivoTrue(pageable);
    }

    @Override
    @Transactional
    public Usuario autenticar(String login, String senha) {
        if (login == null || login.isBlank()) throw new BusinessException("O login deve ser informado");
        if (senha == null || senha.isBlank()) throw new BusinessException("A senha deve ser informada");
        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login);
        if (usuarioOpt.isEmpty()) throw new UnauthorizedException("Login ou senha inválidos.");
        Usuario usuario = usuarioOpt.get();
        if (!Boolean.TRUE.equals(usuario.getAtivo()) || usuario.getPessoa() == null
                || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) {
            throw new UnauthorizedException("Login ou senha inválidos.");
        }
        String senhaArmazenada = usuario.getSenha();
        boolean senhaValida = senhaArmazenada != null && senhaArmazenada.startsWith("$2")
                ? codificadorSenha.matches(senha, senhaArmazenada) : senha.equals(senhaArmazenada);
        if (!senhaValida) throw new UnauthorizedException("Login ou senha inválidos.");
        if (senhaArmazenada != null && !senhaArmazenada.startsWith("$2")) {
            usuario.setSenha(codificadorSenha.encode(senha));
            usuarioRepository.save(usuario);
        }
        return usuario;
    }

    private boolean perfilValido(String perfil) {
        return perfil != null && (perfil.equalsIgnoreCase("ADMIN") || perfil.equalsIgnoreCase("ALUNO"));
    }
}
