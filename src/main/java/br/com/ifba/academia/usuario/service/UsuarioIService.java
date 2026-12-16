package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.usuario.entity.Usuario;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UsuarioIService {
    
    Usuario findById(Long id);
    
    List<Usuario> findAll();

    Page<Usuario> findAll(Pageable pageable);
    
    Usuario autenticar(String email, String senha);

    void redefinirSenha(Long usuarioId, String novaSenha);
    
    void delete(Long id);

    void desativarAluno(Long id);
    
    Usuario save(Usuario usuario);
        
    Usuario update(Usuario usuario);
    
}
