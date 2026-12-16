# AeroGym — Backend

Backend do AeroGym, sistema acadêmico de gestão de academia. A aplicação oferece uma API REST Spring Boot para autenticação e gerenciamento dos domínios do sistema. O frontend web está no repositório AeroGym-React.

## Arquitetura

A API segue uma organização em camadas: controllers recebem as requisições HTTP, services concentram as regras de negócio, repositories acessam os dados e entities representam o modelo persistido. Os contratos da API usam DTOs para controlar os dados enviados e recebidos.

## Recursos REST

| Método | Rota | Recurso |
|---|---|---|
| `POST` | `/api/usuarios/login` | Autentica um usuário e inicia uma sessão |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/usuarios` | Gerencia usuários; inclui login e encerramento de sessão |
| `DELETE` | `/api/usuarios/{id}/aluno` | Desativa conta, pessoa e sessões do aluno em uma transação |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pessoas` | Gerencia pessoas |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos` | Gerencia planos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos-alunos` | Gerencia vínculos de planos dos alunos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pagamentos` | Gerencia pagamentos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/exercicios` | Gerencia exercícios |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/fichas-treino` | Gerencia fichas e seus itens |
| `GET`, `PUT` | `/api/programacoes-semanais/aluno/{alunoId}` | Consulta e monta a semana de treinos do aluno |
| `GET` | `/api/controle-acesso/aluno/{alunoId}` | Consulta a situação de acesso do aluno |

As rotas usam tokens Bearer; operações administrativas exigem perfil administrador e consultas pessoais são limitadas ao próprio aluno. As senhas são armazenadas com BCrypt. As sessões são persistidas no PostgreSQL sem expiração automática e são revogadas no logout, na desativação ou na atualização da conta.

## Tecnologias

Java 17, Spring Boot, Spring Web MVC, Spring Data JPA, WebClient e PostgreSQL.

As listagens principais aceitam paginação Spring Data por `page`, `size` e `sort`. O backend também consulta o ViaCEP pela rota administrativa `/api/pessoas/cep/{cep}`.

## Documentação detalhada

Consulte a pasta [`documentos`](documentos/README.md) para a visão geral do sistema, arquitetura, módulos de domínio, tecnologias, configuração e API REST.

## Configuração inicial do administrador

Para avaliação, o backend cria um administrador de demonstração em um banco sem usuários: login `admin@aerogym.local`, senha `SenhaSuperForte` e CPF `00000000000`. A tela de login React exibe essas credenciais. Como são públicas, use essa conta somente com dados de demonstração; personalize os valores pelas variáveis `BOOTSTRAP_ADMIN_LOGIN`, `BOOTSTRAP_ADMIN_PASSWORD` e `BOOTSTRAP_ADMIN_CPF` antes de usar dados reais.

## Banco PostgreSQL

O backend usa `spring.jpa.hibernate.ddl-auto=update` para criar as tabelas em um banco vazio e aplicar atualizações compatíveis de schema. O banco usado por esta instalação já está na estrutura esperada pela aplicação. Esse recurso do Hibernate não converte automaticamente bancos legados com modelos diferentes.

## Escopo atual

A API REST publicada neste projeto cobre os domínios de usuários, pessoas, planos, pagamentos, exercícios, fichas de treino, vínculos de plano e controle de acesso. A interface web consome esses recursos diretamente.

O frontend React está no repositório [AeroGym-React](https://github.com/evandrolopes000777/AeroGym-React).
