# 📘 Relatório de Análise Crítica do Projeto 👨‍💻

## 1. Informações do grupo
- **🎓 Curso:** Engenharia de Software
- **📘 Disciplina:** Laboratório de Desenvolvimento de Software
- **🗓 Período:** 4° Período
- **👨‍🏫 Professor(a):** Prof. Cristiano de Macêdo Neto
- **👥 Membros do Grupo:** Ana Carolina Machado ([@acmachado48](https://github.com/acmachado48)) e Marcos Paulo da Silva Laine ([@MarcosLaine](https://github.com/MarcosLaine))

---

## 📌 2. Identificação do Projeto
- **Nome do projeto:** Sistema de Moeda Estudantil
- **Integrantes do outro grupo:** Lucas Gonçalves dos Santos ([@devglucas](https://github.com/devglucas)) e João Victor ([@jaofr](https://github.com/jaofr))
- **Link do repositório:** https://github.com/devglucas/Lab03S01---Moeda-Estudantil
- **Versão analisada:** commit `3c592b6` da branch `main` (30/11/2026). O `HEAD` atual (`ecd1068`) só acrescenta o PDF do relatório do outro grupo, então o código analisado é o mesmo.
- **Pull requests submetidos pelo seu grupo:**

  | 👤 Integrante | 🔧 Refatoração | 🔗 Link do PR |
  |--------------|---------------|----------------|
  | :octocat: <a href="https://github.com/acmachado48">Ana Carolina Machado</a> | Eliminação de código duplicado na validação de Aluno e Professor | _[link do PR]_ |
  | :octocat: <a href="https://github.com/MarcosLaine">Marcos Laine</a> | Substituição de números mágicos por constantes nomeadas | _[link do PR]_ |
  | :octocat: _[Ana Carolina ou Marcos]_ | Renomeação do repositório no `ProfessorService` | _[link do PR]_ |
  | :octocat: _[Ana Carolina ou Marcos]_ | Extração da checagem de inteiro positivo duplicada em `TransacaoService` e `TrocaService` | _[link do PR]_ |

---

## 🧱 3. Arquitetura e Tecnologias Utilizadas

O projeto separa back-end e front-end em `codigo/back` e `codigo/front`, que se comunicam por uma **API REST em JSON**. O README chama a arquitetura de MVC. Na prática, o back-end vai além e usa **cinco camadas** bem delimitadas:

```
Tela React -> fetch (src/api.js) -> Controller -> Service -> Repository -> Model (SQLAlchemy) -> SQLite
```

### 🏗️ Backend — Python / Flask
O back-end foi escrito em **Python 3.11** com **Flask 3.0**. Diferente do template de referência, o projeto **não usa Spring Boot**. As camadas são:

- **Controllers** (`app/controllers`): há um *blueprint* do Flask por recurso (auth, aluno, professor, empresa, instituição, transação, vantagem e troca). Eles só recebem a requisição, chamam o service e devolvem JSON.
- **Services** (`app/services`): concentram as regras de negócio e as validações. Não importam Flask nem SQLAlchemy e lançam erros de negócio (`DadosInvalidos`, `NaoAutenticado`, `AcessoNegado`, `NaoEncontrado`, `Conflito`), definidos em `services/erros.py`.
- **Repositories** (`app/repositories`): são o único ponto de acesso ao banco e herdam de `base_repository.py`.
- **Models** (`app/models`): são entidades mapeadas pelo SQLAlchemy. `Aluno`, `Professor` e `Empresa` herdam de `Usuario` (`polymorphic_identity`), o que garante que o e-mail de login seja único entre todos os perfis.

Tecnologias empregadas:
- Flask 3.0.3, Flask-SQLAlchemy 3.1.1 (SQLAlchemy 2) e Flask-Cors 4.0.1
- SQLite, com o arquivo local em desenvolvimento e um volume persistente do Railway em produção
- PyJWT 2.13 (token válido por 8 horas) e bcrypt 5.0 (hash de senhas)
- segno 1.6.6 (QR Code dos cupons) e e-mail pela API HTTP do Mailtrap ou por SMTP
- Gunicorn 23 (servidor WSGI em produção) e pytest 8.3

### 🎨 Views
O projeto **não usa renderização server-side** (Thymeleaf ou Jinja) para as telas. A única renderização no servidor são os **templates de e-mail** em `app/templates/email`, que existem em versão `.txt` e `.html` para cada notificação (cupom do aluno, confirmação para a empresa, envio do professor e moedas recebidas).

### 🌐 Frontend — React + Vite
O front-end é uma SPA em **React 19.1** com **Vite 7.1**, JavaScript e CSS puro. O projeto **não usa Next.js**. Características:
- Só duas dependências de produção (`react` e `react-dom`): não há biblioteca de rotas nem de estado. As telas são alternadas dentro de `App.jsx`.
- As páginas ficam em `src/pages` (Login, Cadastro, Alunos, Professores, Empresas, Transação, Extrato, Vantagem, CatálogoVantagens, TrocasEmpresa), e os componentes reutilizáveis em `src/components` (`Aviso`, `Campo`).
- O acesso à API é centralizado em `src/api.js`, que lê a URL de `VITE_API_URL`, e a sessão (token) fica em `src/sessao.js`.

### 🔄 Integração entre Camadas
- O back-end expõe endpoints REST sob `/api`, e o front-end os consome via `fetch`, enviando o JWT no header `Authorization`.
- As rotas protegidas usam o decorador `exige_perfil` (`app/autenticacao.py`), que valida o token e recusa perfis sem permissão.
- Os erros de negócio são convertidos de forma centralizada em `app/__init__.py` (`@app.errorhandler(ErroDeNegocio)`) para o formato `{"erro", "campos"}`, com status 400, 401, 403, 404 ou 409.
- Front-end e back-end são implantados como serviços separados no Railway, cada um com seu `railway.json`.

> [!TIP]
> A separação em services e repositories, introduzida no PR #2, foi a melhor decisão de arquitetura do projeto: ela permite testar as regras de negócio com repositórios falsos, sem banco. A ausência de roteamento no front-end, por outro lado, faz com que as telas não tenham URL própria e não possam ser recarregadas ou compartilhadas.

---

## 🗂️ 4. Organização do GitHub e Fluxo de Trabalho Colaborativo

### 4.1. Estrutura do Repositório e Documentação
* **Estrutura de Pastas:** a raiz separa `codigo/back`, `codigo/front`, `docs` e `contribuicoes`, e a divisão é clara. No back-end, as pastas seguem as camadas (`controllers`, `services`, `repositories`, `models`, `templates`), e os testes ficam em `codigo/back/tests`.
  * Há pontos de desorganização:
    * O arquivo `JSONTESTES.txt` está solto na raiz, com exemplos de requisição sem acentuação.
    * A pasta `contribuicoes/` mistura `Proj1` e `proj2` na capitalização.
    * Não existe `.gitignore` na raiz, apenas em `codigo/back` e `codigo/front`.
* **Documentação Essencial:** o `README.md` é **bastante completo**. Ele traz:
    * **Descrição** do projeto, dos três perfis de usuário e das funcionalidades implementadas e planejadas.
    * **Requisitos** de ambiente, com a stack e as versões de cada tecnologia (Python 3.11+, React 19.1, Vite 7.1 etc.).
    * **Instruções de inicialização**: variáveis de ambiente, instalação de dependências, execução local, deploy no Railway, estrutura de pastas e testes, além de uma tabela com os endpoints da API.
  * A pasta `docs/` também é rica: diagramas de caso de uso, classe, componentes, implantação, comunicação e sequência (com o fonte `.puml` e a imagem `.png`), modelo ER (`.puml`, `.png` e `.sql`) e histórias de usuário.

### 4.2. Gerenciamento de Tarefas (Issues)
* **Uso de Issues:** o repositório **não tem nenhuma Issue**, nem aberta nem fechada. Também não há *labels*, *milestones* ou um GitHub Project associado.
  * O planejamento ficou em `docs/historias-de-usuario.md` e nos arquivos de `contribuicoes/`, o que impede rastrear quem fez cada tarefa e vincular PRs às funcionalidades.

### 4.3. Fluxo de Trabalho (Pull Requests e Branches)
* **Branches:** a partir da segunda sprint, o grupo passou a usar *feature branches* por sprint (`lucas-sprint3`, `lucas-sprint4`, `lucas-corrige-limite-email`), mescladas na `main`. Não existe branch `develop`. O histórico também tem merges diretos na `main` (`Merge branch 'main' of ...`, `Merge remote-tracking branch 'origin/lucas-sprint2'`), sinal de que nem tudo passou por PR.
* **Pull Requests (PRs):** há **7 PRs**, todos mesclados.
    * **Descrições:** os títulos dos PRs mais recentes são descritivos (por exemplo, *"Sprint 4: QR Code do cupom, deploy no Railway e diagrama de implantação"*). Já os primeiros têm títulos genéricos (*"Features/lucas"*, *"Features/lucas sprint3"*).
    * **Vínculo com Issues:** nenhum, já que o repositório não tem Issues.
    * **Code Review:** todos os PRs foram abertos e mesclados pelo próprio autor (`devglucas`), sem revisão de outro integrante.
* **Numeração e tamanho dos PRs:** os PRs #1 a #7 correspondem às branches `features/lucas`, `features/service-repository`, `features/lucas-sprint3`, `lucas-sprint2`, `lucas-sprint3`, `lucas-sprint4` e `lucas-corrige-limite-email`. O tamanho varia muito: o PR #6 (Sprint 4) reúne cerca de 12 commits e altera 21 arquivos (+544/−60 linhas), misturando QR Code, deploy e documentação. Isso dificulta a revisão e vai contra a prática de PRs pequenos e focados.
* **Distribuição das contribuições:** dos 184 commits, cerca de 142 são do mesmo integrante, registrados com dois nomes diferentes ("Lucas Gonçalves" e "Lucas Gonçalves dos Santos"). Os demais são de "franca0118" (33), "Jao fr" (5) e "Joao" (4). A participação é bastante desigual, e as identidades duplicadas distorcem as estatísticas do GitHub.

#### Análise detalhada de um PR: #7 (`lucas-corrige-limite-email`)
O PR #7 é o melhor exemplo do repositório, pelos motivos abaixo:
* **Escopo único:** 1 commit (`fix: espera a janela de limite do Mailtrap antes de desistir do e-mail`), 2 arquivos (`email_service.py` e `test_email.py`) e +62/−16 linhas.
* **Problema bem tratado:** o Mailtrap limita os envios em janelas de 10 segundos, e as 3 tentativas com 2 s de espera não atravessavam a janela. O PR passa para 4 tentativas com 5 s de espera, respeita o header `Retry-After` (limitado a `ESPERA_MAXIMA = 30` s) e documenta a razão do ajuste em comentário.
* **Boa refatoração embutida:** o parâmetro `limitado(erro)` (booleano) virou `espera_se_limitado(erro)`, que devolve os segundos de espera ou `None`. Assim, a decisão de repetir e o tempo de espera ficam no mesmo ponto, e o SMTP e a API HTTP seguem o mesmo contrato. Os valores soltos viraram constantes nomeadas (`TENTATIVAS`, `ESPERA_ENTRE_TENTATIVAS`, `ESPERA_MAXIMA`).
* **Testes junto da correção:** `test_email.py` teve cerca de 40 linhas alteradas para cobrir o novo comportamento.
* **Pontos fracos:** o PR foi aberto e mesclado pelo próprio autor, sem revisão, e não cita Issue. Como a espera acontece na fila em segundo plano (`ThreadPoolExecutor` com 1 thread), um `Retry-After` de até 30 s atrasa todos os e-mails seguintes, o que seria bom registrar na descrição.

### 4.4. Padrões de Commits e Versionamento
* **Padrão de Commits:** o projeto usa **Conventional Commits** na maior parte do histórico: 152 de 184 mensagens começam com `feat:`, `fix:`, `docs:`, `refactor:`, `test:` ou `chore:`. As mensagens são descritivas e em português, por exemplo `fix: espera a janela de limite do Mailtrap antes de desistir do e-mail`. O próprio README recomenda o padrão na seção de contribuição.
* **Versionamento (Releases/Tags):** o repositório **não tem tags nem releases**. As três releases pedidas pelo enunciado não estão marcadas no histórico (por exemplo, `v1.0.0`, `v2.0.0`, `v3.0.0`).

---

## 🖥️ 5. Dificuldade para Configuração do Ambiente

O grupo configurou o projeto do zero, seguindo apenas o README, num ambiente Linux limpo. **Não houve nenhum erro bloqueante.**

### 5.1. Requisitos de Linguagem e Ferramentas de Build
* **Versão do Python:** o README informa Python 3.11+, e o arquivo `codigo/back/.python-version` fixa a versão. A informação está documentada.
* **Ferramenta de Build:** no back-end, o `pip install -r requirements.txt` instalou todas as dependências sem conflito. No front-end, o `npm ci` instalou a partir do `package-lock.json` e o `npm run build` gerou o bundle sem erros (JS de 206 kB, 65 kB com gzip).
* **Dependências e Compatibilidade:** todas as dependências do `requirements.txt` têm versão fixada, **exceto `python-dotenv`**. Uma atualização futura dessa biblioteca pode quebrar a instalação sem aviso.

### 5.2. Configuração de Persistência e Variáveis de Ambiente
* **Arquivos de Configuração:** existem `.env.example` comentados no back-end e no front-end, explicando cada variável. Os arquivos `.env` reais estão no `.gitignore`.
* **Variáveis de Ambiente:**
  * Todas estão documentadas no README e no `.env.example`: `SECRET_KEY`, `MAILTRAP_API_TOKEN`, `MAILTRAP_INBOX_ID`, `MAIL_*`, `DATABASE_URL`, `UPLOAD_FOLDER` e `FRONTEND_ORIGIN` no back-end, e `VITE_API_URL` no front-end.
  * Nenhuma é obrigatória para rodar localmente:
    * Sem credenciais de e-mail, as mensagens são só registradas no log.
    * Sem `SECRET_KEY`, é usada uma chave padrão de desenvolvimento (ver seção 6.3).
* **Banco de Dados Local:** não é preciso instalar SGBD. O SQLite é criado automaticamente na primeira execução, as instituições de ensino são pré-cadastradas, e o script `seed_demo.py` popula dados de demonstração.

### 5.3. Aspectos a Analisar e Soluções Aplicadas

| Aspecto | Situação encontrada |
| :--- | :--- |
| Linguagem | Python 3.11+ (back) e Node.js (front), documentados |
| Ferramenta de build | pip (back) e npm + Vite (front) |
| Dependências | Instalaram sem conflito; `python-dotenv` sem versão fixa |
| Banco de dados | SQLite criado automaticamente; sem Docker |
| Configuração | `.env.example` comentado nas duas aplicações |
| Testes | `pytest` executou **104 testes, todos passando** (≈29 s) |

* **Passos para subir:**
  1. `git clone` do repositório.
  2. Em `codigo/back`: criar um ambiente virtual, rodar `pip install -r requirements.txt`, copiar `.env.example` para `.env` e executar `python run.py` (opcionalmente, rodar `python seed_demo.py` antes).
  3. Em `codigo/front`: rodar `npm install`, copiar `.env.example` para `.env` e executar `npm run dev`.
* **Soluções aplicadas:** nenhuma correção foi necessária.
* **Sugestões:**
  * O README poderia mostrar os comandos de criação do ambiente virtual em Windows e Linux/macOS.
  * Um `docker-compose.yml` subiria as duas aplicações com um único comando.

---

## 🔎 6. Análise de Qualidade do Código e Testes

### 6.1. Design e Princípios SOLID
* **Coesão e Acoplamento:** não há *God Class*. Os maiores services têm cerca de 130 linhas (`aluno_service.py` com 133, `professor_service.py` com 131 e `email_service.py` com 138). O acoplamento é baixo, porque os services recebem os repositórios pelo construtor (injeção de dependência), por exemplo `TransacaoService(transacoes=None, alunos=None, notificacoes=None)`.
* **Pontos positivos de design:** `ErroDeNegocio` carrega o status HTTP em cada subclasse (`services/erros.py`), o que dispensa `if` de status nos controllers; `TrocaService` gera o código do cupom com `secrets` (e não `random`), em alfabeto sem caracteres ambíguos, e tenta de novo se houver colisão (`TENTATIVAS_CODIGO`); e as operações de débito, crédito e registro são gravadas no mesmo commit (`transacoes.registrar`), o que garante atomicidade.
* **Princípios SOLID:** o **SRP** é respeitado entre as camadas, já que o controller não conhece regras de negócio e o service não conhece HTTP nem SQL. O **DIP** é parcialmente aplicado: os services dependem de repositórios injetáveis, mas criam implementações concretas como padrão (`professores or ProfessorRepository()`).
* **Code Smells:**
    * **Duplicated Code:** os métodos `_validar`, `_verificar_unicos` e `_salvar` são praticamente idênticos em `app/services/aluno_service.py` (linhas 94–133) e `app/services/professor_service.py` (linhas 92–131). Esse ponto é tratado na Refatoração 1.
    * **Magic Number:** `self.saldo += 1000` em `app/models/professor.py` (linha 30), `len(...) != 11` na validação de CPF dos dois services e `len(senha) >= 6` em `app/validacao.py` (linha 33). Esse ponto é tratado na Refatoração 2.
    * **Nome pouco expressivo:** em `app/services/professor_service.py`, o repositório se chama `self.professor`, no singular (linha 18). Isso gera trechos ambíguos como `self.professor.remover(professor)` (linha 85). Esse ponto é tratado na Refatoração 3.
    * **Duplicated Code (validação de inteiros):** a regra "inteiro maior que zero, sem aceitar `bool`" existe como função privada `_inteiro_positivo` em `app/services/transacao_service.py` (linhas 84–85) e reaparece escrita por extenso em `app/services/troca_service.py` (linha 49). Esse ponto é tratado na Refatoração 4.
    * **Duplicação parcial em `EmpresaService`:** o `_validar` de `app/services/empresa_service.py` (linhas 71–86) repete as regras de e-mail e senha de Aluno e Professor. Só o CNPJ e a instituição diferem. Ao generalizar a validação (Refatoração 1), a empresa poderia reaproveitar os mesmos trechos. O `14` do CNPJ (linha 77) também é um número mágico.
    * **Código morto:** `Professor.receber_moedas_semestre()` existe, mas nenhuma rota ou agendamento o chama. O crédito semestral consta como "planejado" no README.

### 6.2. Testabilidade e Cobertura
* **Presença de Testes:** o back-end tem testes unitários e de integração em `codigo/back/tests`, organizados em 12 arquivos por recurso (`test_aluno.py`, `test_troca.py`, `test_transacao.py`, `test_email.py` etc.). O front-end **não tem testes**: o `package.json` só tem os scripts `dev`, `build` e `preview`.
* **Cobertura (medida):** executamos `pytest --cov=app`, que mediu **95% de cobertura** no back-end (1192 instruções, 54 não cobertas).
    * **Qualidade dos Testes:** `test_services.py` testa a camada Service isoladamente, e os demais arquivos testam o fluxo completo pelos endpoints, com o cliente de teste do Flask e um banco temporário (`conftest.py`).
    * **Mocking:** os testes de service usam repositórios falsos em vez de *mocks* de biblioteca, o que a injeção de dependência pelo construtor torna simples. O envio de e-mail também é isolado nos testes (`test_email.py`).
    * **Rede de segurança das refatorações:** aplicamos as quatro refatorações numa cópia local e rodamos a suíte completa depois de cada uma. Os **104 testes continuam passando** (≈29 s), o que dá confiança de que o comportamento não mudou.
    * **Ponto de atenção:** a execução gera avisos `ResourceWarning: unclosed database`, o que indica conexões SQLite não fechadas ao fim dos testes.

### 6.3. Segurança e Tratamento de Erros (OWASP Top 10)
* **Validação de Entrada:**
  * Os services validam campos obrigatórios, formato de e-mail (regex), tamanho do CPF/CNPJ, tamanho da senha e existência da instituição.
  * O acesso ao banco passa pelo ORM, o que **evita SQL Injection**.
  * As fotos de vantagens são limitadas a PNG, JPG ou WEBP de até 5 MB (`MAX_CONTENT_LENGTH`, com tratamento do erro 413).
  * **Ponto fraco:** CPF e CNPJ só têm a **quantidade de dígitos** conferida, sem os dígitos verificadores, então `111.111.111-11` é aceito.
* **Tratamento de Credenciais:**
  * As senhas são armazenadas apenas como hash **bcrypt**.
  * Os tokens JWT expiram em 8 horas e carregam o perfil, conferido por `exige_perfil` em cada rota.
  * **Ponto fraco:** em `app/__init__.py` (linha 43), se `SECRET_KEY` não estiver definida, a aplicação usa a chave fixa `"dev-moeda-estudantil-troque-esta-chave"`, que está publicada no repositório. Se o deploy esquecer a variável, qualquer pessoa consegue forjar tokens válidos. Isso se enquadra em *A02 – Cryptographic Failures* e *A05 – Security Misconfiguration*. Em produção, a aplicação deveria se recusar a iniciar sem a chave.
* **Tratamento de Exceções:** os erros de negócio são tratados de forma centralizada e devolvem mensagens claras, sem expor *stack traces*. Não existe, porém, um *handler* genérico para erros inesperados (500): nesse caso, o retorno depende do modo de execução do Flask, e não do formato JSON padrão da API.

---

## 🚀 7. Sugestões de Melhorias

1. **Segurança da chave JWT:** remover o valor padrão de `SECRET_KEY` em produção e fazer a aplicação falhar na inicialização se a variável não estiver definida. Também convém validar os dígitos verificadores de CPF e CNPJ.
2. **Automação e CI/CD:** criar uma pipeline no **GitHub Actions** que rode o `pytest` (com o relatório de cobertura) e o `npm run build` a cada Pull Request, e proteger a branch `main` contra *push* direto.
3. **Gerenciamento de tarefas e revisão:** usar **Issues** com *labels* e *milestones* por sprint, vincular os PRs às Issues e exigir revisão de outro integrante antes do merge.
4. **Versionamento:** criar **tags e releases** para cada entrega (`v1.0.0`, `v2.0.0`, `v3.0.0`), conforme as três releases do enunciado, e adicionar um `.mailmap` para unificar as identidades de autor.
5. **Testes e qualidade no front-end:** adicionar **Vitest** e **Testing Library** para os componentes e **ESLint** para o padrão de código. No back-end, corrigir as conexões SQLite não fechadas nos testes.
6. **Funcionalidade pendente e roteamento:**
   * Implementar o crédito semestral de 1.000 moedas, por exemplo com um comando `flask creditar-semestre` agendado como *cron job* no Railway.
   * Adotar o **React Router**, para que cada tela tenha URL própria.
7. **Notificações por e-mail mais robustas:** a fila de envio (`_fila` em `notificacao_service.py`) fica só em memória. Se o processo reiniciar ou o Gunicorn rodar com vários workers, e-mails pendentes (inclusive cupons) são perdidos, e a ordem entre workers não é garantida. Convém registrar o envio e o status no banco (ou usar uma fila externa, como RQ ou Celery) para permitir reenvio.
8. **Handler genérico de erro 500:** registrar `@app.errorhandler(Exception)` que loga o erro e devolve `{"erro": "Erro interno"}`, mantendo o contrato JSON da API.
9. **Tamanho dos PRs:** dividir entregas grandes, como o PR #6 (21 arquivos), em PRs menores por funcionalidade, seguindo o exemplo do PR #7.
10. **Organização do repositório:**
   * Fixar a versão de `python-dotenv`.
   * Mover `JSONTESTES.txt` para `docs/`, de preferência como coleção do Postman ou Insomnia.
   * Padronizar os nomes em `contribuicoes/` e adicionar um `.gitignore` na raiz.

---

## 🔧 8. Refatorações Propostas (4 partes do código)

### 1️⃣ Refatoração 1 – Remoção de Código Duplicado

**Arquivos:** `codigo/back/app/services/aluno_service.py` (linhas 94–133), `codigo/back/app/services/professor_service.py` (linhas 92–131) e `codigo/back/app/validacao.py`
**Pull Request:** _[link do PR]_

#### 🔴 Antes
```python
# aluno_service.py (o mesmo bloco se repete em professor_service.py)
def _validar(self, dados, obrigatorios):
    """Valida o corpo da requisição e devolve a instituição escolhida."""
    campos = faltantes(dados, obrigatorios)

    if "email" not in campos and not email_valido(texto(dados, "email")):
        campos["email"] = "E-mail inválido"

    if "cpf" not in campos and len(apenas_digitos(texto(dados, "cpf"))) != 11:
        campos["cpf"] = "O CPF deve ter 11 dígitos"

    # Na criação a senha é obrigatória; na edição só é validada se vier preenchida.
    senha = dados.get("senha")
    if "senha" not in campos and senha not in (None, "") and not senha_valida(senha):
        campos["senha"] = "A senha deve ter no mínimo 6 caracteres"

    instituicao = None
    if "instituicaoId" not in campos:
        try:
            instituicao = self.instituicoes.buscar_por_id(int(dados["instituicaoId"]))
        except (TypeError, ValueError):
            instituicao = None
        if instituicao is None:
            campos["instituicaoId"] = "Instituição de ensino não encontrada"

    if campos:
        raise DadosInvalidos("Dados inválidos", campos)
    return instituicao
```

#### 🟢 Depois
```python
# validacao.py — lógica comum extraída para um único lugar
def validar_pessoa(dados, obrigatorios, instituicoes):
    """Valida e-mail, CPF, senha e instituição de aluno ou professor
    e devolve a instituição escolhida."""
    campos = faltantes(dados, obrigatorios)

    if "email" not in campos and not email_valido(texto(dados, "email")):
        campos["email"] = "E-mail inválido"

    if "cpf" not in campos and len(apenas_digitos(texto(dados, "cpf"))) != 11:
        campos["cpf"] = "O CPF deve ter 11 dígitos"

    # Na criação a senha é obrigatória; na edição só é validada se vier preenchida.
    senha = dados.get("senha")
    if "senha" not in campos and senha not in (None, "") and not senha_valida(senha):
        campos["senha"] = "A senha deve ter no mínimo 6 caracteres"

    instituicao = None
    if "instituicaoId" not in campos:
        try:
            instituicao = instituicoes.buscar_por_id(int(dados["instituicaoId"]))
        except (TypeError, ValueError):
            instituicao = None
        if instituicao is None:
            campos["instituicaoId"] = "Instituição de ensino não encontrada"

    if campos:
        raise DadosInvalidos("Dados inválidos", campos)
    return instituicao


# aluno_service.py e professor_service.py
def _validar(self, dados, obrigatorios):
    return validar_pessoa(dados, obrigatorios, self.instituicoes)
```

#### ✔ Tipo de refatoração aplicada
- **Extract Function / Replace Duplicated Code with Method**

#### 📝 Justificativa
O mesmo bloco de cerca de 25 linhas estava copiado nos dois services. Assim, qualquer mudança numa regra (por exemplo, passar a validar os dígitos verificadores do CPF ou alterar o tamanho mínimo da senha) precisava ser replicada manualmente, com risco de as regras divergirem. Com a extração, a regra passa a ter um único ponto de manutenção. O comportamento não muda: as mensagens, os códigos de erro e os campos retornados são idênticos, e os 104 testes continuam passando.

---

### 2️⃣ Refatoração 2 – Substituição de Números Mágicos por Constantes

**Arquivos:** `codigo/back/app/models/professor.py` (linha 30), `codigo/back/app/validacao.py` (linha 33), as validações de CPF nos services e, pelo mesmo motivo, o CNPJ de 14 dígitos em `codigo/back/app/services/empresa_service.py` (linha 77, a constante `DIGITOS_CNPJ = 14`)
**Pull Request:** _[link do PR]_

#### 🔴 Antes
```python
# models/professor.py
def receber_moedas_semestre(self):
    self.saldo += 1000

# validacao.py
def senha_valida(senha):
    return isinstance(senha, str) and len(senha) >= 6

# aluno_service.py / professor_service.py
if "cpf" not in campos and len(apenas_digitos(texto(dados, "cpf"))) != 11:
    campos["cpf"] = "O CPF deve ter 11 dígitos"
```

#### 🟢 Depois
```python
# models/professor.py
MOEDAS_POR_SEMESTRE = 1000

def receber_moedas_semestre(self):
    self.saldo += MOEDAS_POR_SEMESTRE

# validacao.py
TAMANHO_MINIMO_SENHA = 6
DIGITOS_CPF = 11

def senha_valida(senha):
    return isinstance(senha, str) and len(senha) >= TAMANHO_MINIMO_SENHA

# aluno_service.py / professor_service.py
if "cpf" not in campos and len(apenas_digitos(texto(dados, "cpf"))) != DIGITOS_CPF:
    campos["cpf"] = f"O CPF deve ter {DIGITOS_CPF} dígitos"
```

#### ✔ Tipo de refatoração aplicada
- **Replace Magic Number with Symbolic Constant**

#### 📝 Justificativa
Os valores `1000`, `11` e `6` são regras de negócio do enunciado (moedas por semestre, formato do CPF e política de senha), mas apareciam como literais soltos no código. Com constantes nomeadas, a intenção fica explícita para quem lê, e cada regra passa a ser alterada num único lugar. Os valores e as mensagens continuam iguais, então o comportamento não muda.

---

### 3️⃣ Refatoração 3 – Melhoria de Nomes (Rename Field)

**Arquivo:** `codigo/back/app/services/professor_service.py` (linhas 18, 24, 27, 85, 124 e 129)
**Pull Request:** _[link do PR]_

#### 🔴 Antes
```python
def __init__(self, professores=None, usuarios=None, instituicoes=None, transacoes=None):
    self.professor = professores or ProfessorRepository()
    ...

def listar(self):
    return self.professor.listar()

def remover(self, professor_id):
    ...
    self.professor.remover(professor)
```

#### 🟢 Depois
```python
def __init__(self, professores=None, usuarios=None, instituicoes=None, transacoes=None):
    self.professores = professores or ProfessorRepository()
    ...

def listar(self):
    return self.professores.listar()

def remover(self, professor_id):
    ...
    self.professores.remover(professor)
```

#### ✔ Tipo de refatoração aplicada
- **Rename Field**

#### 📝 Justificativa
O atributo `self.professor` guarda um **repositório** (uma coleção de professores), mas o nome no singular sugere uma entidade. Isso gera linhas ambíguas como `self.professor.remover(professor)`, em que dois nomes quase iguais significam coisas diferentes. O próprio parâmetro do construtor já se chama `professores`, e o `AlunoService` segue esse padrão (`self.alunos`). A renomeação deixa o código consistente entre os services sem alterar nenhum comportamento.

---

### 4️⃣ Refatoração 4 – Extração de Função Duplicada (Move Function)

**Arquivos:** `codigo/back/app/validacao.py`, `codigo/back/app/services/transacao_service.py` (linhas 61, 63 e 84–85) e `codigo/back/app/services/troca_service.py` (linha 49)
**Pull Request:** _[link do PR]_

#### 🔴 Antes
```python
# transacao_service.py
def _validar_envio(self, dados):
    ...
    if not _inteiro_positivo(dados.get("alunoId")):
        campos["alunoId"] = "Selecione o aluno"
    if not _inteiro_positivo(dados.get("valor")):
        campos["valor"] = "Informe um número inteiro maior que zero"
    ...

def _inteiro_positivo(valor):
    return isinstance(valor, int) and not isinstance(valor, bool) and valor > 0


# troca_service.py — a mesma regra, escrita por extenso
def _buscar_vantagem(self, vantagem_id):
    if not isinstance(vantagem_id, int) or isinstance(vantagem_id, bool) or vantagem_id <= 0:
        raise DadosInvalidos("Dados inválidos", {"vantagemId": "Escolha uma vantagem"})
    ...
```

#### 🟢 Depois
```python
# validacao.py — um único ponto para a regra
def inteiro_positivo(valor):
    """True só para inteiros maiores que zero (``True``/``False`` não valem)."""
    return isinstance(valor, int) and not isinstance(valor, bool) and valor > 0


# transacao_service.py
from app.validacao import inteiro_positivo
...
if not inteiro_positivo(dados.get("alunoId")):
    campos["alunoId"] = "Selecione o aluno"
if not inteiro_positivo(dados.get("valor")):
    campos["valor"] = "Informe um número inteiro maior que zero"


# troca_service.py
from app.validacao import inteiro_positivo
...
def _buscar_vantagem(self, vantagem_id):
    if not inteiro_positivo(vantagem_id):
        raise DadosInvalidos("Dados inválidos", {"vantagemId": "Escolha uma vantagem"})
    ...
```

#### ✔ Tipo de refatoração aplicada
- **Move Function** (de `transacao_service.py` para `validacao.py`) e **Replace Inline Code with Function Call** (em `troca_service.py`)

#### 📝 Justificativa
A regra "inteiro positivo, rejeitando `True` e `False`" é sutil, porque em Python `bool` é subclasse de `int`. Ela existia como função privada num service e reescrita à mão, com a condição invertida e três cláusulas, em outro. Se uma das cópias fosse corrigida, a outra poderia continuar com o bug, e a condição longa do `TrocaService` era difícil de ler. Com a função em `validacao.py`, que já reúne os validadores compartilhados (`texto`, `email_valido`, `senha_valida`), o nome revela a intenção, a regra tem um único lugar de manutenção e qualquer service futuro (por exemplo, validar `vantagemId` ou `custo`) pode reutilizá-la. Aplicamos a mudança numa cópia local do projeto e os **104 testes continuaram passando**, sem alteração de mensagens ou de status HTTP.

---

## 9. 📄 Conclusão

O Sistema de Moeda Estudantil é um projeto maduro para uma versão final. Os destaques são:
- **arquitetura em camadas** bem aplicada, com controllers finos, regras de negócio isoladas nos services e acesso ao banco restrito aos repositories;
- **cobertura de testes de 95%** no back-end, com 104 testes passando;
- **README e documentação de modelagem** acima da média;
- **ambiente** que sobe sem nenhuma correção;
- **PRs focados e bem justificados nos casos mais recentes**, como o PR #7, que une correção, refatoração e testes num escopo pequeno.

Os problemas encontrados não são de funcionamento, e sim de **manutenibilidade**: código duplicado entre services, números mágicos e nomenclatura inconsistente. As quatro refatorações propostas tratam exatamente esses pontos, melhorando a legibilidade e concentrando as regras de negócio num único lugar, sem alterar o comportamento do sistema.

As principais oportunidades de melhoria ficam fora do código:
- a gestão do trabalho colaborativo (sem Issues, sem revisão de PRs e com contribuição concentrada num único integrante);
- o versionamento (sem tags nem releases);
- a automação (sem CI);
- um ponto de segurança relevante: a chave JWT padrão publicada no repositório.

O processo reforçou a importância da **refatoração contínua**, da **revisão estruturada de código** e de boas práticas de colaboração para manter um software sustentável ao longo do seu ciclo de vida.

---

## 10. 📚 Referências
- Revisando alterações em Pull Requests:
  https://docs.github.com/pt/pull-requests/collaborating-with-pull-requests/reviewing-changes-in-pull-requests/commenting-on-a-pull-request

- Guia oficial de **Conventional Commits**:
  https://www.conventionalcommits.org/pt-br/v1.0.0/

- FOWLER, Martin. *Refactoring: Improving the Design of Existing Code*. 2. ed. Addison-Wesley, 2018. Catálogo online: https://refactoring.com/catalog/

- Catálogo de refatorações usadas: [Extract Function](https://refactoring.com/catalog/extractFunction.html), [Move Function](https://refactoring.com/catalog/moveFunction.html), [Rename Field](https://refactoring.com/catalog/renameField.html) e [Replace Magic Literal](https://refactoring.com/catalog/replaceMagicLiteral.html)

- Documentação do Flask:
  https://flask.palletsprojects.com/

- OWASP Top 10 e Cheat Sheets (segurança em aplicações web):
  https://owasp.org/Top10/ e https://cheatsheetseries.owasp.org/

---