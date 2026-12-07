# Documentação do AeroGym

Este diretório reúne a visão funcional e técnica do backend AeroGym. Os textos descrevem os controllers REST, serviços, DTOs, entidades e configurações presentes no repositório.

## Índice

1. [Visão geral do projeto](visao-geral.md)
2. [Arquitetura e estrutura de pastas](arquitetura-e-estrutura.md)
3. [Domínio e módulos](dominio-e-modulos.md)
4. [Tecnologias e configurações](tecnologias-e-configuracao.md)
5. [API REST](api-rest.md)

## Escopo descrito

O repositório contém módulos de gestão de academia e uma API REST Spring Boot para autenticação e gerenciamento de usuários, pessoas, planos, exercícios, matrículas, pagamentos, treinos e controle de acesso. Os controllers REST são os contratos consumidos pelo AeroGym-React.

## Ponto de entrada

A classe principal é `br.com.ifba.academia.AcademiaApplication`, em `src/main/java/br/com/ifba/academia/AcademiaApplication.java`.
