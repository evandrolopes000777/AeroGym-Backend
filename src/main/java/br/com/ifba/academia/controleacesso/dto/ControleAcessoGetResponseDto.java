package br.com.ifba.academia.controleacesso.dto;

public record ControleAcessoGetResponseDto(Long alunoId, boolean acessoLiberado, String mensagem) { }
