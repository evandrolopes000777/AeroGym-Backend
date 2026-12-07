# Visão geral do AeroGym

## O que é

AeroGym é um sistema acadêmico de gestão de academia. O backend mantém cadastros e regras relacionadas a pessoas, usuários, planos, pagamentos, exercícios e fichas de treino. Também contém uma regra de verificação de acesso à academia com base no plano ativo e na situação dos pagamentos.


O frontend React é mantido em outro repositório, conforme indicado no README do backend.

## Público e objetivos

O sistema atende à administração da academia e aos alunos. A modelagem permite manter dados pessoais e credenciais de acesso separados, associar alunos a planos, registrar pagamentos, montar fichas de treino e verificar condições de acesso.

Na API atual, as operações de listagem, consulta e manutenção de usuários são administrativas. A autenticação retorna um token de sessão temporário para as chamadas protegidas.

## O que está disponível hoje

- Persistência relacional com PostgreSQL e mapeamento JPA.
- Cadastro e consulta de usuários pela API REST.
- Autenticação com senha BCrypt e sessões persistidas no PostgreSQL, sem expiração automática; logout e mudanças de conta revogam os tokens.
- Módulos de domínio para pessoas, planos, vínculos aluno-plano, pagamentos, exercícios e fichas de treino.
- Criação do administrador de demonstração quando o banco ainda não possui usuários.

O administrador inicial é criado com credenciais de demonstração quando o banco ainda não possui usuários. A tela de login do frontend exibe essas credenciais; configure valores próprios no ambiente do backend antes de usar dados reais.
