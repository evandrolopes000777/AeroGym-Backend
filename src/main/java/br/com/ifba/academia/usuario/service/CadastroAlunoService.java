package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.dto.CadastroAlunoRequestDto;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.entity.Perfil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class CadastroAlunoService {
    private final PessoaIService pessoaService;
    private final UsuarioIService usuarioService;

    public CadastroAlunoService(PessoaIService pessoaService, UsuarioIService usuarioService) {
        this.pessoaService = pessoaService;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Usuario cadastrar(CadastroAlunoRequestDto requisicao) {
        Pessoa pessoa = new Aluno();
        pessoa.setNome(requisicao.getNome().trim());
        pessoa.setCpf(requisicao.getCpf());
        pessoa.setTelefone(requisicao.getTelefone() == null ? null : requisicao.getTelefone().trim());
        pessoa.setDataNascimento(requisicao.getDataNascimento());

        Pessoa pessoaSalva = pessoaService.save(pessoa);

        Usuario usuario = new Usuario();
        usuario.setEmail(requisicao.getEmail().trim().toLowerCase(Locale.ROOT));
        usuario.setSenha(requisicao.getSenha());
        usuario.setPerfil(new Perfil(Perfil.ALUNO));
        usuario.setPessoa(pessoaSalva);

        return usuarioService.save(usuario);
    }
}
