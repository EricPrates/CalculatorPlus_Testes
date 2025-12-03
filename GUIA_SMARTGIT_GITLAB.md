# Guia Completo: SmartGit + Git + GitLab
#Comandos Servidor produção
entrar na pasta do projeto
ssh -i ~/Aws_vianna_2025_teste.pem ec2-user@52.54.34.39

#Comandos Servidor homologação
entrar na pasta do projeto

ssh -i ~/Aws_vianna_2025_teste.pem ubuntu@44.219.93.219
ssh -i ~/Aws_vianna_2025_teste.pem ec2-user@52.54.34.39
#Homologação
#IP: http://44.219.93.219:9000
#Produção
#IP: http://52.54.34.39:80
## 1. SMARTGIT - Interface Gráfica

### 1.1 Abrir Repositório
1. **File → Open** ou **Add Repository**
2. Navegue até a pasta do projeto
3. Selecione a pasta raiz (onde está o `.git`)

### 1.2 Interface Principal

**Áreas importantes:**
- **Working Tree**: Mostra arquivos modificados (alterações pendentes)
- **Log/History**: Histórico de commits
- **Branches**: Lista de branches locais e remotas
- **Files**: Arquivos do projeto com status

### 1.3 Workflow Básico no SmartGit

#### Fazer Alterações
1. Edite arquivos no seu editor
2. Vá para aba **Working Tree**
3. Arquivos modificados aparecem em vermelho/laranja

#### Stage (Preparar para Commit)
1. Selecione os arquivos modificados
2. Clique com botão direito → **Stage**
3. Ou arraste para área "Staged Changes"
4. Ou use botão **Stage** na toolbar

#### Commit
1. Clique no botão **Commit** (ou Ctrl+K)
2. Escreva mensagem descritiva:
   - Linha 1: Resumo curto (50 caracteres)
   - Linha 2: Vazia
   - Linha 3+: Detalhes (opcional)
3. Clique em **Commit**

#### Push (Enviar para GitLab)
1. Clique no botão **Push** (ou Ctrl+Shift+K)
2. Confirme a branch de destino
3. Clique em **Push**

#### Pull (Baixar do GitLab)
1. Clique no botão **Pull** (ou Ctrl+Shift+L)
2. Confirme o merge se houver alterações

### 1.4 Trabalhando com Branches

#### Criar Nova Branch
1. **Branch → Add Branch**
2. Digite o nome (ex: `feature/nova-funcionalidade`)
3. Marque **"Check out new branch"**
4. Clique em **Add Branch**

#### Mudar de Branch (Check Out)
1. Localize a branch no painel de branches
2. Clique com botão direito
3. Selecione **Check Out**

**Nota:** Se "Check Out" estiver desabilitado:
- Você já está nessa branch, OU
- Há alterações não commitadas (faça commit ou stash primeiro)

#### Fazer Merge
1. Mude para a branch de destino (ex: `main`)
2. **Branch → Merge**
3. Selecione a branch de origem
4. Escolha **"Create Merge-Commit"**
5. Clique em **Merge**
6. Faça **Push**

#### Deletar Branch
1. Clique com botão direito na branch
2. **Delete**
3. Confirme

### 1.5 Resolver Conflitos
1. SmartGit mostra arquivos em conflito
2. Clique com botão direito → **Resolve**
3. Use o **Conflict Solver** integrado
4. Escolha as alterações corretas
5. Salve e marque como resolvido
6. Faça commit

### 1.6 Stash (Guardar Alterações Temporariamente)
1. **Local → Stash**
2. Digite descrição
3. Clique em **Stash**

Para recuperar:
1. **Local → Unstash**
2. Selecione o stash
3. Clique em **Apply**

### 1.7 Ver Branches Remotas
1. **Menu Remote → Fetch** (ou botão Fetch / Ctrl+T)
2. Pressione **F5** para atualizar
3. No painel de branches, procure por **"Remote Branches"** ou **"origin"**
4. Expanda para ver branches remotas
5. Clique com botão direito em uma branch remota → **Check Out** para criar branch local

---

## 2. COMANDOS GIT (Linha de Comando)

### 2.1 Configuração Inicial
```bash
# Configurar nome e email
git config --global user.name "Seu Nome"
git config --global user.email "seu@email.com"

# Ver configurações
git config --list
```

### 2.2 Comandos Básicos

#### Status e Informações
```bash
# Ver status do repositório
git status

# Ver histórico de commits
git log
git log --oneline --graph --all

# Ver diferenças
git diff                    # Alterações não staged
git diff --staged          # Alterações staged
git diff branch1 branch2   # Diferença entre branches
```

#### Adicionar e Commitar
```bash
# Adicionar arquivos
git add arquivo.txt        # Arquivo específico
git add .                  # Todos os arquivos
git add *.java            # Todos .java

# Commitar
git commit -m "Mensagem do commit"
git commit -am "Mensagem"  # Add + commit (só arquivos já rastreados)

# Corrigir último commit
git commit --amend -m "Nova mensagem"
```

#### Push e Pull
```bash
# Enviar para remoto
git push origin main
git push origin develop
git push -u origin nova-branch  # Primeira vez

# Baixar do remoto
git pull origin main
git fetch origin           # Só baixa, não faz merge
```

### 2.3 Branches

```bash
# Listar branches
git branch                 # Locais
git branch -r             # Remotas
git branch -a             # Todas

# Criar branch
git branch nova-branch

# Criar e mudar para branch
git checkout -b nova-branch

# Mudar de branch
git checkout main
git switch develop        # Comando mais novo

# Deletar branch
git branch -d nome-branch          # Local
git push origin --delete nome-branch  # Remota

# Renomear branch
git branch -m novo-nome
```

### 2.4 Merge e Rebase

```bash
# Merge (juntar branches)
git checkout main
git merge develop

# Rebase (reescrever histórico)
git checkout feature
git rebase main

# Abortar merge/rebase
git merge --abort
git rebase --abort
```

### 2.5 Stash

```bash
# Guardar alterações
git stash
git stash save "Descrição"

# Listar stashes
git stash list

# Aplicar stash
git stash apply           # Mantém o stash
git stash pop            # Remove o stash

# Deletar stash
git stash drop stash@{0}
git stash clear          # Todos
```

### 2.6 Desfazer Alterações

```bash
# Descartar alterações não commitadas
git restore arquivo.txt
git checkout -- arquivo.txt

# Desfazer stage
git restore --staged arquivo.txt
git reset HEAD arquivo.txt

# Desfazer commit (mantém alterações)
git reset --soft HEAD~1

# Desfazer commit (descarta alterações)
git reset --hard HEAD~1

# Reverter commit (cria novo commit)
git revert commit-hash
```

### 2.7 Remoto

```bash
# Ver remotos
git remote -v

# Adicionar remoto
git remote add origin https://gitlab.com/user/repo.git

# Mudar URL do remoto
git remote set-url origin nova-url

# Remover remoto
git remote remove origin
```

### 2.8 Tags

```bash
# Criar tag
git tag v1.0.0
git tag -a v1.0.0 -m "Versão 1.0.0"

# Listar tags
git tag

# Push de tags
git push origin v1.0.0
git push origin --tags

# Deletar tag
git tag -d v1.0.0
git push origin --delete v1.0.0
```

---

## 3. GITLAB - Gerenciamento de Projeto

### 3.1 Issues (Tarefas/Bugs)

#### Criar Issue
1. No GitLab: **Issues → New Issue**
2. Preencha:
   - **Title**: Título descritivo
   - **Description**: Detalhes, passos para reproduzir
   - **Assignee**: Quem vai resolver
   - **Labels**: bug, feature, enhancement, etc.
   - **Milestone**: Versão/Sprint
   - **Due Date**: Prazo
3. Clique em **Create Issue**

#### Tipos de Labels Comuns
- `bug` - Erro no código
- `feature` - Nova funcionalidade
- `enhancement` - Melhoria
- `documentation` - Documentação
- `help wanted` - Precisa de ajuda
- `priority::high` - Alta prioridade

#### Fechar Issue via Commit
No commit, use palavras-chave:
```bash
git commit -m "Corrige bug de login. Closes #15"
git commit -m "Implementa nova feature. Fixes #23"
git commit -m "Adiciona documentação. Refs #10"
```

**Palavras-chave:**
- `Refs #15` - Apenas referencia a issue
- `Closes #15` - Fecha a issue automaticamente
- `Fixes #15` - Fecha a issue automaticamente
- `Resolves #15` - Fecha a issue automaticamente

### 3.2 Milestones (Versões/Sprints)

#### Criar Milestone
1. **Issues → Milestones → New Milestone**
2. Preencha:
   - **Title**: v1.0.0 ou Sprint 1
   - **Description**: Objetivos
   - **Start Date**: Data início
   - **Due Date**: Data fim
3. Clique em **Create Milestone**

#### Associar Issues a Milestone
1. Abra a issue
2. No campo **Milestone**, selecione
3. Salve

#### Acompanhar Progresso
- **Issues → Milestones**
- Veja % de conclusão
- Issues abertas vs fechadas

### 3.3 Boards (Kanban)

#### Criar Board
1. **Issues → Boards → New Board**
2. Configure colunas:
   - **Open** (Aberto)
   - **In Progress** (Em Progresso)
   - **Review** (Em Revisão)
   - **Closed** (Fechado)

#### Usar Board
1. Arraste issues entre colunas
2. Atualiza automaticamente os labels
3. Visualização clara do fluxo

### 3.4 Merge Requests (Pull Requests)

#### Criar Merge Request
1. **Merge Requests → New Merge Request**
2. Selecione:
   - **Source branch**: sua branch (ex: `feature/login`)
   - **Target branch**: destino (ex: `develop` ou `main`)
3. Preencha:
   - **Title**: Descrição clara
   - **Description**: Detalhes, closes #issue
   - **Assignee**: Revisor
   - **Milestone**: Versão
4. Clique em **Create Merge Request**

#### Aprovar e Fazer Merge
1. Revisor analisa código
2. Comenta se necessário
3. Aprova
4. Clique em **Merge**

#### Opções de Merge
- **Merge commit**: Mantém histórico completo
- **Squash**: Junta commits em um só
- **Rebase**: Reescreve histórico linear

### 3.5 CI/CD Pipelines

#### Ver Pipelines
1. **CI/CD → Pipelines**
2. Veja status: running, passed, failed
3. Clique para ver detalhes de cada job

#### Ver Logs de Job
1. Clique no job (ex: `test`)
2. Veja output completo
3. Identifique erros

#### Reexecutar Pipeline
1. Clique nos 3 pontos
2. **Retry**

### 3.6 Variáveis de Ambiente

#### Configurar Variáveis
1. **Settings → CI/CD → Variables**
2. Clique em **Add Variable**
3. Preencha:
   - **Key**: PROD_SSH_KEY
   - **Value**: Conteúdo da chave
   - **Type**: Variable ou File
   - **Protected**: Marque para branches protegidas
   - **Masked**: Oculta nos logs
4. Clique em **Add Variable**

### 3.7 Protected Branches

#### Proteger Branch
1. **Settings → Repository → Protected Branches**
2. Selecione branch (ex: `main`)
3. Configure:
   - **Allowed to merge**: Maintainers
   - **Allowed to push**: No one
4. Salve

Isso força uso de Merge Requests.

---

## 4. WORKFLOW COMPLETO INTEGRADO

### 4.1 Fluxo de Desenvolvimento

#### 1. Criar Issue no GitLab
```
Título: Implementar autenticação de usuário
Labels: feature, priority::high
Milestone: v1.0.0
Assignee: Você
```

#### 2. Criar Branch Localmente
```bash
# Via SmartGit: Branch → Add Branch
# Ou via comando:
git checkout develop
git checkout -b feature/15-implementar-autenticacao

# Nomear branch relacionada à issue:
git checkout -b 15-implementar-autenticacao
```

#### 3. Desenvolver
```bash
# Fazer alterações nos arquivos
# No SmartGit: Working Tree mostra alterações
```

#### 4. Commit
```bash
# Via SmartGit: Stage → Commit
# Ou via comando:
git add .
git commit -m "Implementa autenticação JWT. Refs #15"
```

#### 5. Push
```bash
# Via SmartGit: Push
# Ou via comando:
git push -u origin feature/15-implementar-autenticacao
```

#### 6. Criar Merge Request no GitLab
```
Source: feature/15-implementar-autenticacao
Target: develop
Título: Implementa autenticação de usuário
Descrição: 
- Adiciona JWT
- Valida tokens
- Closes #15

Assignee: Revisor
Milestone: v1.0.0
```

#### 7. Code Review
- Revisor analisa código
- Comenta melhorias
- Aprova

#### 8. Merge
- Pipeline CI/CD passa
- Merge para `develop`
- Deploy automático em homologação

#### 9. Testar em Homologação
- QA testa funcionalidade
- Se OK, criar MR de `develop` → `main`

#### 10. Deploy em Produção
- Merge para `main`
- Pipeline roda
- Deploy automático em produção
- Issue fechada automaticamente

### 4.2 Sincronização SmartGit ↔ GitLab

#### Issues
- GitLab: Crie e gerencie issues
- SmartGit: Referencie no commit (`Refs #15`, `Closes #15`)
- GitLab: Issue fecha automaticamente

#### Branches
- SmartGit: Crie branch localmente
- SmartGit: Push → aparece no GitLab
- GitLab: Branches remotas aparecem no SmartGit após Fetch

#### Merge Requests
- GitLab: Crie MR
- SmartGit: Veja branches remotas
- GitLab: Faça merge
- SmartGit: Pull para atualizar

#### CI/CD
- SmartGit: Push
- GitLab: Pipeline roda automaticamente
- GitLab: Veja status e logs
- SmartGit: Veja commits com status (✓ ou ✗)

---

## 5. ESTRUTURA DE BRANCHES

### 5.1 Git Flow Simplificado

```
main (produção)
  ↑
develop (homologação)
  ↑
feature/nome (desenvolvimento)
```

### 5.2 Branches Principais

#### main
- Código em produção
- Sempre estável
- Deploy automático em servidor de produção
- Apenas via Merge Request

#### develop
- Código em homologação
- Integração de features
- Deploy automático em servidor de homologação
- Testes antes de ir para produção

### 5.3 Branches de Suporte

#### feature/nome
- Novas funcionalidades
- Criada a partir de `develop`
- Merge de volta para `develop`
- Exemplo: `feature/15-login`, `feature/dashboard`

#### hotfix/nome
- Correções urgentes em produção
- Criada a partir de `main`
- Merge para `main` E `develop`
- Exemplo: `hotfix/bug-critico`

#### bugfix/nome
- Correções de bugs
- Criada a partir de `develop`
- Merge para `develop`
- Exemplo: `bugfix/validacao-email`

---

## 6. BOAS PRÁTICAS

### 6.1 Commits
- Mensagens claras e descritivas
- Commits pequenos e focados
- Use convenção: `feat:`, `fix:`, `docs:`, `refactor:`
- Referencie issues: `Refs #15`, `Closes #23`

**Exemplos:**
```bash
git commit -m "feat: Adiciona autenticação JWT. Refs #15"
git commit -m "fix: Corrige validação de email. Closes #23"
git commit -m "docs: Atualiza README com instruções. Refs #10"
git commit -m "refactor: Melhora performance do login"
```

### 6.2 Branches
- `main` - Produção (sempre estável)
- `develop` - Homologação (integração)
- `feature/nome` - Novas funcionalidades
- `hotfix/nome` - Correções urgentes
- `bugfix/nome` - Correções de bugs

### 6.3 Merge Requests
- Título descritivo
- Descrição completa
- Referencie issues
- Peça code review
- Aguarde CI/CD passar

### 6.4 Issues
- Título claro
- Descrição detalhada
- Labels apropriados
- Milestone definido
- Assignee atribuído

### 6.5 CI/CD
- Testes automatizados
- Deploy automático em homologação
- Deploy manual/aprovado em produção
- Notificações de falhas

---

## 7. ATALHOS ÚTEIS

### SmartGit
- `Ctrl+K` - Commit
- `Ctrl+Shift+K` - Push
- `Ctrl+Shift+L` - Pull
- `Ctrl+T` - Fetch
- `F5` - Refresh

### Git Bash
- `git status` - Status
- `git log --oneline` - Log resumido
- `git branch` - Listar branches
- `git checkout -` - Voltar para branch anterior

---

## 8. TROUBLESHOOTING

### SmartGit não mostra alterações
- Pressione F5 para atualizar
- Verifique se está na aba "Working Tree"
- Verifique se os arquivos estão salvos

### Check Out desabilitado
- Você já está nessa branch
- Há alterações não commitadas (commit ou stash primeiro)

### Push rejeitado
- Branch protegida (use Merge Request)
- Conflitos (faça pull primeiro)
- Sem permissão (verifique acesso)

### Conflitos de Merge
- Use Conflict Solver do SmartGit
- Ou edite manualmente os arquivos
- Marque como resolvido
- Faça commit

### Pipeline falhando
- Veja logs no GitLab
- Verifique testes
- Verifique variáveis de ambiente
- Verifique configuração do `.gitlab-ci.yml`

### Branch remota não aparece no SmartGit
- Faça Fetch (Remote → Fetch ou Ctrl+T)
- Pressione F5 para atualizar
- Verifique se está mostrando branches remotas (View → Branches)

---

## 9. EXEMPLOS PRÁTICOS

### Exemplo 1: Criar feature e fazer merge

```bash
# 1. Atualizar develop
git checkout develop
git pull origin develop

# 2. Criar branch de feature
git checkout -b feature/20-adicionar-relatorios

# 3. Desenvolver
# ... fazer alterações ...

# 4. Commit
git add .
git commit -m "feat: Adiciona relatórios de vendas. Refs #20"

# 5. Push
git push -u origin feature/20-adicionar-relatorios

# 6. Criar MR no GitLab (web)
# Source: feature/20-adicionar-relatorios → Target: develop

# 7. Após aprovação, merge no GitLab

# 8. Atualizar develop local
git checkout develop
git pull origin develop

# 9. Deletar branch local
git branch -d feature/20-adicionar-relatorios
```

### Exemplo 2: Hotfix urgente

```bash
# 1. Criar hotfix a partir da main
git checkout main
git pull origin main
git checkout -b hotfix/bug-critico

# 2. Corrigir bug
# ... fazer correção ...

# 3. Commit
git add .
git commit -m "fix: Corrige bug crítico no login. Closes #25"

# 4. Push
git push -u origin hotfix/bug-critico

# 5. Criar MR para main
# Source: hotfix/bug-critico → Target: main

# 6. Após merge, criar MR para develop também
# Source: hotfix/bug-critico → Target: develop
```

### Exemplo 3: Resolver conflito

```bash
# 1. Tentar merge
git checkout develop
git merge feature/minha-feature

# 2. Se houver conflito
# CONFLICT (content): Merge conflict in arquivo.java

# 3. Ver arquivos em conflito
git status

# 4. Editar arquivo e resolver conflito
# Remover marcadores: <<<<<<<, =======, >>>>>>>

# 5. Adicionar arquivo resolvido
git add arquivo.java

# 6. Finalizar merge
git commit -m "Resolve conflito no merge de feature/minha-feature"

# 7. Push
git push origin develop
```

---

## 10. RECURSOS ADICIONAIS

### Documentação Oficial
- Git: https://git-scm.com/doc
- GitLab: https://docs.gitlab.com
- SmartGit: https://www.syntevo.com/smartgit/documentation/

### Tutoriais
- Git Basics: https://git-scm.com/book/en/v2
- GitLab CI/CD: https://docs.gitlab.com/ee/ci/
- Git Flow: https://nvie.com/posts/a-successful-git-branching-model/

### Cheat Sheets
- Git: https://education.github.com/git-cheat-sheet-education.pdf
- GitLab: https://about.gitlab.com/images/press/git-cheat-sheet.pdf

---

**Criado para o projeto Calculator Plus**
**Data: Dezembro 2024**
