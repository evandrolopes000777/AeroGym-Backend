# AeroGym — Backend

Backend do AeroGym, sistema acadêmico de gestão de academia. A aplicação oferece uma API REST Spring Boot para autenticação e gerenciamento dos principais domínios do sistema. As telas Swing existentes servem como referência funcional e visual para a futura interface web.

## Arquitetura

A API segue uma organização em camadas: controllers recebem as requisições HTTP, services concentram as regras de negócio, repositories acessam os dados e entities representam o modelo persistido. Os contratos da API usam DTOs para controlar os dados enviados e recebidos.

## Recursos REST

| Método | Rota | Recurso |
|---|---|---|
| `POST` | `/api/usuarios/login` | Autentica um usuário e inicia uma sessão |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/usuarios` | Gerencia usuários; inclui login e encerramento de sessão |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pessoas` | Gerencia pessoas |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos` | Gerencia planos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos-alunos` | Gerencia vínculos de planos dos alunos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pagamentos` | Gerencia pagamentos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/exercicios` | Gerencia exercícios |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/fichas-treino` | Gerencia fichas e seus itens |
| `GET` | `/api/controle-acesso/aluno/{alunoId}` | Consulta a situação de acesso do aluno |

As rotas usam sessão por token; operações administrativas exigem perfil administrador e consultas pessoais são limitadas ao próprio aluno. As senhas são armazenadas com BCrypt; as sessões temporárias expiram após 30 minutos.

## Tecnologias

Java 17, Spring Boot, Spring Web, Spring Data JPA e PostgreSQL.

## Documentação detalhada

Consulte a pasta [`documentos`](documentos/README.md) para a visão geral do sistema, arquitetura, módulos de domínio, tecnologias, configuração e API REST.

## Escopo atual

A API REST publicada neste projeto cobre os domínios de usuários, pessoas, planos, pagamentos, exercícios, fichas de treino, vínculos de plano e controle de acesso. As telas Swing permanecem no código como referência para o frontend web futuro.

O frontend React está no repositório [AeroGym-React](https://github.com/evandrolopes000777/AeroGym-React).
