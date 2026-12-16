package br.com.ifba.academia.infrastructure.config;

import br.com.ifba.academia.pessoa.entity.Administrador;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InicializadorAdministrador implements CommandLineRunner {
    private final UsuarioIService usuarioService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    private final PessoaIService pessoaService;
    private final String email;
    private final String senha;
    private final String cpf;

    public InicializadorAdministrador(
            UsuarioIService usuarioService,
            PessoaIService pessoaService,
            @Value("${aerogym.bootstrap.admin.email:}") String email,
            @Value("${aerogym.bootstrap.admin.password:}") String senha,
            @Value("${aerogym.bootstrap.admin.cpf:}") String cpf) {
        this.usuarioService = usuarioService;
        this.pessoaService = pessoaService;
        this.email = email;
        this.senha = senha;
        this.cpf = cpf;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || senha.isBlank() || cpf.isBlank() || usuarioRepository.count() > 0) {
            return;
        }

        Pessoa pessoa = new Administrador();
        pessoa.setNome("Administrador AeroGym");
        pessoa.setCpf(cpf);
        pessoa.setDataNascimento(LocalDate.of(2000, 1, 1));
        pessoa = pessoaService.save(pessoa);

        Usuario administrador = new Usuario();
        administrador.setEmail(email);
        administrador.setSenha(senha);
        administrador.setPerfil(br.com.ifba.academia.usuario.entity.PerfilUsuario.ADMIN);
        administrador.setPessoa(pessoa);
        usuarioService.save(administrador);
    }
}


