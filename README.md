# AeroGym — Backend

Backend do AeroGym, sistema acadêmico de gestão de academia. A aplicação oferece uma API REST Spring Boot para autenticação e gerenciamento dos domínios do sistema. O frontend web está no repositório AeroGym-React.

## Arquitetura

A API segue uma organização em camadas: controllers recebem as requisições HTTP, services concentram as regras de negócio, repositories acessam os dados e entities representam o modelo persistido. Os contratos da API usam DTOs para controlar os dados enviados e recebidos.

## Recursos REST

| Método | Rota | Recurso |
|---|---|---|
| `POST` | `/api/usuarios/autenticar` | Autentica um usuário pelo e-mail e inicia uma sessão |
| `POST` | `/api/usuarios/recuperacao-senha/solicitar` | Envia um código de recuperação ao e-mail cadastrado |
| `POST` | `/api/usuarios/recuperacao-senha/validar` | Valida o código de recuperação |
| `POST` | `/api/usuarios/recuperacao-senha/redefinir` | Redefine a senha com o token de uso único |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/usuarios` | Gerencia usuários e encerramento de sessão |
| `DELETE` | `/api/usuarios/{id}/aluno` | Desativa conta, pessoa e sessões do aluno em uma transação |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pessoas` | Gerencia pessoas |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos` | Gerencia planos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/planos-alunos` | Gerencia vínculos de planos dos alunos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/pagamentos` | Gerencia pagamentos |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/exercicios` | Gerencia exercícios |
| `GET`, `POST`, `PUT`, `DELETE` | `/api/fichas-treino` | Gerencia fichas e seus itens |
| `GET`, `PUT` | `/api/programacoes-semanais/aluno/{alunoId}` | Consulta e monta a semana de treinos do aluno |
| `GET` | `/api/controle-acesso/aluno/{alunoId}` | Consulta a situação de acesso do aluno |

As rotas usam tokens Bearer; operações administrativas exigem perfil administrador e consultas pessoais são limitadas ao próprio aluno. As senhas são armazenadas com BCrypt. As sessões são persistidas no PostgreSQL, expiram após 12 horas por padrão e são revogadas no logout, na desativação ou na atualização da conta.

## Envio de e-mail e recuperação de senha

O envio usa Gmail SMTP com STARTTLS. Configure `AEROGYM_SMTP_USERNAME` e `AEROGYM_SMTP_PASSWORD` no ambiente de execução. Para desenvolvimento local, copie `.env.example` para `.env` na pasta do backend e preencha a senha de app; o arquivo é carregado automaticamente e ignorado pelo Git. O código expira em 10 minutos, permite até cinco tentativas e limita novos envios para a mesma conta a um por minuto. A solicitação sempre responde da mesma forma para evitar revelar se um endereço está cadastrado.

## Tecnologias

Java 17, Spring Boot, Spring Web MVC, Spring Data JPA, WebClient e PostgreSQL.

As listagens principais aceitam paginação Spring Data por `page`, `size` e `sort`. O backend também consulta o ViaCEP pela rota administrativa `/api/pessoas/cep/{cep}`.

## Documentação detalhada

Consulte a pasta [`documentos`](documentos/README.md) para a visão geral do sistema, arquitetura, módulos de domínio, tecnologias, configuração e API REST.

## Configuração inicial do administrador

O backend pode criar um administrador inicial quando `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD` e `BOOTSTRAP_ADMIN_CPF` estão configurados e o banco ainda não tem usuários. Não há credenciais padrão embutidas. Durante o desenvolvimento, a tela React só exibe dicas de acesso se `VITE_TEST_EMAIL` e `VITE_TEST_PASSWORD` estiverem configuradas.

## Banco PostgreSQL

O backend usa ddl-auto=update para criar tabelas em um banco vazio e aplicar atualizações compatíveis de schema.

## Escopo atual

A API REST publicada neste projeto cobre os domínios de usuários, pessoas, planos, pagamentos, exercícios, fichas de treino, vínculos de plano e controle de acesso. A interface web consome esses recursos diretamente.

O frontend React está no repositório [AeroGym-React](https://github.com/evandrolopes000777/AeroGym-React).
