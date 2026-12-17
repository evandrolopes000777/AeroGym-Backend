package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.entity.Perfil;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.repository.PerfilRepository;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.Set;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UsuarioIService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private PessoaIService pessoaService;

    @Autowired
    private SessaoAutenticacaoService sessaoAutenticacaoService;

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Autowired
    private PasswordEncoder codificadorSenha;

    @Autowired
    private Validator validator;

    @Override
    @Transactional
    public Usuario save(Usuario usuario) {
        if (usuario == null) throw new BusinessException("Os dados do usuário são obrigatórios.");
        if (usuario.getId() != null) throw new BusinessException("O ID deve ser nulo para cadastrar um usuário.");
        String email = normalizarEmail(usuario.getEmail());
        validarEmail(email);
        validarSenha(usuario.getSenha());
        Pessoa pessoa = obterPessoaAtiva(usuario.getPessoa());
        Perfil perfil = obterPerfil(usuario.getPerfil());
        validarPerfilPessoa(perfil, pessoa);
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictException("Já existe um usuário cadastrado com este e-mail.");
        }

        usuario.setEmail(email);
        usuario.setPessoa(pessoa);
        usuario.setPerfil(perfil);
        usuario.setSenha(codificadorSenha.encode(usuario.getSenha()));
        usuario.setAtivo(true);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario update(Usuario dadosAtualizados) {
        if (dadosAtualizados == null || dadosAtualizados.getId() == null) {
            throw new BusinessException("O ID é obrigatório para atualizar o usuário.");
        }

        Usuario usuario = usuarioRepository.findById(dadosAtualizados.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        String email = normalizarEmail(dadosAtualizados.getEmail());
        validarEmail(email);
        if (usuarioRepository.existsByEmailAndIdNot(email, usuario.getId())) {
            throw new ConflictException("Já existe um usuário cadastrado com este e-mail.");
        }

        Pessoa pessoa = dadosAtualizados.getPessoa() == null
                ? usuario.getPessoa() : obterPessoaAtiva(dadosAtualizados.getPessoa());
        Perfil perfil = dadosAtualizados.getPerfil() == null
                ? usuario.getPerfil() : obterPerfil(dadosAtualizados.getPerfil());
        validarPerfilPessoa(perfil, pessoa);

        usuario.setEmail(email);
        usuario.setPerfil(perfil);
        usuario.setPessoa(pessoa);
        String novaSenha = dadosAtualizados.getSenha();
        boolean senhaJaArmazenada = novaSenha != null && novaSenha.startsWith("$2")
                && novaSenha.equals(usuario.getSenha());
        if (novaSenha != null && !novaSenha.isBlank() && !senhaJaArmazenada) {
            validarSenha(novaSenha);
            usuario.setSenha(codificadorSenha.encode(novaSenha));
        }

        Usuario salvo = usuarioRepository.save(usuario);
        sessaoAutenticacaoService.revogarTodasDoUsuario(salvo.getId());
        return salvo;
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public void redefinirSenha(Long usuarioId, String novaSenha) {
        if (usuarioId == null) {
            throw new BusinessException("O usuário da redefinição de senha é obrigatório.");
        }
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        if (!Boolean.TRUE.equals(usuario.getAtivo()) || usuario.getPessoa() == null
                || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) {
            throw new UnauthorizedException("A conta não está ativa.");
        }
        validarSenha(novaSenha);
        usuario.setSenha(codificadorSenha.encode(novaSenha));
        usuarioRepository.save(usuario);
        sessaoAutenticacaoService.revogarTodasDoUsuario(usuario.getId());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) throw new BusinessException("O ID é obrigatório para desativar um usuário.");
        usuarioAutorizacaoService.exigirOutroUsuario(id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ConflictException("Este usuário já está desativado.");
        }
        validarPerfilPessoa(usuario.getPerfil(), usuario.getPessoa());
        if (Perfil.ALUNO.equalsIgnoreCase(usuario.getPerfil().getNome()) && usuario.getPessoa() != null) {
            pessoaService.delete(usuario.getPessoa().getId());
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
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        if (!Perfil.ALUNO.equalsIgnoreCase(usuario.getPerfil().getNome())
                || !(usuario.getPessoa() instanceof Aluno)) {
            throw new BusinessException("A operação de desativação conjunta só aceita contas de aluno.");
        }
        delete(id);
    }

    @Override
    public Usuario findById(Long id) {
        if (id == null) throw new BusinessException("O ID é obrigatório.");
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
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
    public Usuario autenticar(String email, String senha) {
        email = normalizarEmail(email);
        validarEmail(email);
        if (senha == null || senha.isBlank()) throw new BusinessException("A senha deve ser informada.");
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isEmpty()) throw new UnauthorizedException("E-mail ou senha inválidos.");
        Usuario usuario = usuarioOpt.get();
        if (!Boolean.TRUE.equals(usuario.getAtivo()) || usuario.getPessoa() == null
                || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) {
            throw new UnauthorizedException("E-mail ou senha inválidos.");
        }
        validarPerfilPessoa(usuario.getPerfil(), usuario.getPessoa());
        String senhaArmazenada = usuario.getSenha();
        boolean senhaValida = senhaArmazenada != null && senhaArmazenada.startsWith("$2")
                ? codificadorSenha.matches(senha, senhaArmazenada) : senha.equals(senhaArmazenada);
        if (!senhaValida) throw new UnauthorizedException("E-mail ou senha inválidos.");
        if (senhaArmazenada != null && !senhaArmazenada.startsWith("$2")) {
            usuario.setSenha(codificadorSenha.encode(senha));
            usuarioRepository.save(usuario);
        }
        return usuario;
    }

    private Pessoa obterPessoaAtiva(Pessoa referencia) {
        if (referencia == null || referencia.getId() == null) {
            throw new BusinessException("O usuário deve estar vinculado a uma pessoa previamente cadastrada.");
        }
        Pessoa pessoa = pessoaRepository.findById(referencia.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada."));
        if (!Boolean.TRUE.equals(pessoa.getAtivo())) {
            throw new BusinessException("Não é possível criar ou associar usuário a uma pessoa inativa.");
        }
        return pessoa;
    }

    private Perfil obterPerfil(Perfil perfilInformado) {
        if (perfilInformado == null || perfilInformado.getNome() == null || perfilInformado.getNome().isBlank()) {
            throw new BusinessException("O perfil do usuário é obrigatório.");
        }
        String nome = perfilInformado.getNome().trim().toUpperCase(Locale.ROOT);
        if (!Perfil.ADMIN.equals(nome) && !Perfil.ALUNO.equals(nome)) {
            throw new BusinessException("O perfil informado não é válido.");
        }
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new BusinessException("O perfil informado não está cadastrado no sistema."));
    }

    private void validarPerfilPessoa(Perfil perfil, Pessoa pessoa) {
        if (perfil == null || perfil.getNome() == null) {
            throw new BusinessException("O perfil do usuário é obrigatório.");
        }
        if (pessoa == null) {
            throw new BusinessException("O usuário deve estar vinculado a uma pessoa.");
        }
        boolean condizente = Perfil.ALUNO.equalsIgnoreCase(perfil.getNome()) && pessoa instanceof Aluno
                || Perfil.ADMIN.equalsIgnoreCase(perfil.getNome())
                        && pessoa.getTipoPessoa() == br.com.ifba.academia.pessoa.entity.TipoPessoa.ADMINISTRADOR;
        if (!condizente) {
            throw new BusinessException("O perfil da conta deve corresponder ao tipo da pessoa vinculada.");
        }
    }

    private String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private void validarEmail(String email) {
        Set<ConstraintViolation<Usuario>> violacoes = validator.validateValue(Usuario.class, "email", email);
        if (!violacoes.isEmpty()) {
            throw new BusinessException(violacoes.iterator().next().getMessage());
        }
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.isBlank()) throw new BusinessException("O campo senha é obrigatório.");
        if (senha.length() < 5 || senha.length() > 100) {
            throw new BusinessException("A senha deve ter entre 5 e 100 caracteres.");
        }
    }
}
