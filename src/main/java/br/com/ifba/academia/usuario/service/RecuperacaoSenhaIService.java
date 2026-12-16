package br.com.ifba.academia.usuario.service;

public interface RecuperacaoSenhaIService {
    void solicitarCodigo(String email);

    String validarCodigo(String email, String codigo);

    void redefinirSenha(String tokenRedefinicao, String novaSenha);
}
