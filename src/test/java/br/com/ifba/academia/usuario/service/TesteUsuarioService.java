package br.com.ifba.academia.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.ifba.academia.pessoa.entity.Administrador;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import jakarta.validation.Validator;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class TesteUsuarioService {
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PessoaRepository pessoaRepository;
    @Mock private PessoaIService pessoaService;
    @Mock private SessaoAutenticacaoService sessaoAutenticacaoService;
    @Mock private PasswordEncoder codificadorSenha;
    @Mock private Validator validator;
    @InjectMocks private UsuarioService usuarioService;

    @Test
    void atualizarSemNovaSenhaPreservaHashBcryptExistente() {
        Long usuarioId = 4L;
        String email = "admin@example.com";
        String hashExistente = "$2a$10$hash-bcrypt-existente";
        Administrador administrador = new Administrador();
        administrador.setId(7L);

        Usuario existente = new Usuario();
        existente.setId(usuarioId);
        existente.setEmail(email);
        existente.setSenha(hashExistente);
        existente.setPerfil(PerfilUsuario.ADMIN);
        existente.setPessoa(administrador);

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(existente));
        when(validator.validateValue(Usuario.class, "email", email)).thenReturn(Set.of());
        when(usuarioRepository.existsByEmailAndIdNot(email, usuarioId)).thenReturn(false);
        when(usuarioRepository.save(existente)).thenReturn(existente);

        Usuario dadosAtualizados = new Usuario();
        dadosAtualizados.setId(usuarioId);
        dadosAtualizados.setEmail(email);
        dadosAtualizados.setPerfil(PerfilUsuario.ADMIN);

        Usuario atualizado = usuarioService.update(dadosAtualizados);

        assertEquals(hashExistente, atualizado.getSenha());
        verify(codificadorSenha, never()).encode(anyString());
        verify(sessaoAutenticacaoService).revogarTodasDoUsuario(usuarioId);
    }
}
