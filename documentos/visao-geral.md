# Visão geral do AeroGym

## O que é

O **AeroGym** é um sistema de gestão para academias desenvolvido como projeto acadêmico. Ele organiza o dia a dia da operação, reunindo cadastros de alunos e administradores, planos de matrícula, controle de mensalidades, catálogo de exercícios, montagem de fichas de treino e verificação de liberação na catraca conforme a situação financeira e o plano vigente de cada aluno.

A interface web (frontend) é desenvolvida separadamente em um repositório próprio e se comunica com este serviço para exibir e gerenciar todas as informações.

## Público e objetivos

O sistema foi pensado para atender dois perfis principais:

- **Administradores e equipe da academia:** gerenciam cadastros, criam e atualizam planos, registram pagamentos, montam treinos e acompanham a regularidade dos alunos.
- **Alunos:** acessam suas informações, acompanham seus planos e consultam suas fichas e programações de treino.

O objetivo central é garantir que os dados cadastrais, financeiros e de treino fiquem integrados, assegurando que apenas alunos com matrícula ativa e pagamentos em dia tenham acesso liberado.

## O que está disponível hoje

- **Gestão de cadastros e acessos:** cadastro de alunos e administradores com perfis de permissão distintos e acesso autenticado por e-mail e senha.
- **Controle de planos e matrículas:** criação de modalidades de planos (com valores e prazos de duração) e vínculo de cada aluno ao seu plano ativo.
- **Registro financeiro e liberação de acesso:** lançamento de pagamentos vinculados às matrículas e validação automática para saber se o aluno está apto a treinar.
- **Treinos e programação semanal:** catálogo de exercícios, montagem de fichas personalizadas (com séries, repetições e cargas) e organização dos treinos por dia da semana.
- **Acesso inicial de demonstração:** ao iniciar com a base vazia, o sistema cria automaticamente um usuário administrador padrão para facilitar os primeiros testes (recomenda-se alterar essas credenciais antes de utilizar dados reais).
