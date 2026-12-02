# Documentação do AeroGym

Este diretório reúne a visão funcional e técnica do backend AeroGym. Os textos foram escritos a partir da estrutura e dos arquivos existentes no repositório.

## Índice

1. [Visão geral do projeto](visao-geral.md)
2. [Arquitetura e estrutura de pastas](arquitetura-e-estrutura.md)
3. [Domínio e módulos](dominio-e-modulos.md)
4. [Tecnologias e configurações](tecnologias-e-configuracao.md)
5. [API REST](api-rest.md)

## Escopo descrito

O repositório combina módulos de gestão de academia com telas desktop Swing e uma API REST Spring Boot para autenticação e gerenciamento de usuários. A documentação diferencia essas duas partes: os recursos REST atuais ficam no módulo de usuários; os demais módulos são usados pela aplicação desktop e ainda não são endpoints HTTP.

## Ponto de entrada

A classe principal é `br.com.ifba.academia.AcademiaApplication`, em `src/main/java/br/com/ifba/academia/AcademiaApplication.java`.
