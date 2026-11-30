# 🏷️ Sistema de Moeda Estudantil 👨‍💻

> [!NOTE]
> Plataforma que reconhece o mérito acadêmico com uma moeda virtual: professores premiam alunos, e os alunos trocam as moedas por vantagens oferecidas por empresas parceiras.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Sistema de Moeda Estudantil</b> foi desenvolvido na disciplina de <i>Laboratório de Desenvolvimento de Software</i> do curso de Engenharia de Software da PUC Minas. Professores recebem moedas a cada semestre e as distribuem aos alunos como <i>reconhecimento por bom comportamento, participação e desempenho</i>, sempre com um motivo registrado. Os alunos acumulam as moedas e as trocam por <b>produtos e descontos</b> cadastrados por empresas parceiras. Cada resgate gera um <b>cupom com QR Code</b>, enviado por e-mail ao aluno e à empresa para a conferência presencial. O sistema foi construído em três releases, com back-end em <b>Spring Boot</b>, front-end em HTML e JavaScript, autenticação JWT e implantação em nuvem no <b>Render</b> e na <b>Vercel</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo do Projeto" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-Release_3-blue?style=for-the-badge)](https://github.com/acmachado48/Lab03-LabDevSoft) ![Java](https://img.shields.io/badge/Java-21-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-Wrapper-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Render-007ec6?style=for-the-badge&logo=postgresql&logoColor=white) ![H2](https://img.shields.io/badge/H2-dev-007ec6?style=for-the-badge&logo=databricks&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-007ec6?style=for-the-badge&logo=docker&logoColor=white) ![JavaScript](https://img.shields.io/badge/JavaScript-ES6+-007ec6?style=for-the-badge&logo=javascript&logoColor=white) ![GitHub last commit](https://img.shields.io/github/last-commit/acmachado48/Lab03-LabDevSoft?style=for-the-badge&logo=clockify) ![GitHub commit activity](https://img.shields.io/github/commit-activity/m/acmachado48/Lab03-LabDevSoft?style=for-the-badge&color=007ec6&logo=gitkraken) ![GitHub repo size](https://img.shields.io/github/repo-size/acmachado48/Lab03-LabDevSoft?style=for-the-badge&logo=files)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Estratégia de Acesso ao Banco de Dados](#estratégia-de-acesso-ao-banco-de-dados)
  - [Diagramas](#diagramas)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Banco de Dados](#-banco-de-dados)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
- [Deploy](#-deploy)
- [Endpoints da API](#-endpoints-da-api)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🌐 **Demo Online (Front-end):** [labdevsoft.vercel.app](https://labdevsoft.vercel.app)
  > 💻 Front-end estático publicado na Vercel.
* ⚙️ **API (Back-end):** [moeda-api-h4ht.onrender.com](https://moeda-api-h4ht.onrender.com)
  > 🖥️ API Spring Boot em um container Docker no Render, com PostgreSQL gerenciado. No plano gratuito, o serviço "dorme" após 15 minutos sem acesso, e a primeira requisição pode levar cerca de 1 minuto.
* 📖 **Documentação:** [Diagramas](./Docs/Diagramas) | [Histórias de usuário](./Docs/historias-de-usuario.md)

**Usuários de teste** (senha `123456`):

| Perfil | Login |
| :--- | :--- |
| Professor | `carlos.silva` |
| Aluno | `joao.aluno` |
| Administrador | `admin` |

---

## 📝 Sobre o Projeto

O projeto nasceu de um problema comum em sala de aula: **o bom desempenho e a participação dos alunos raramente recebem um reconhecimento concreto**. O sistema cria uma economia simples para isso:

- **Professores** recebem 1.000 moedas por semestre (acumulativas) e as distribuem aos alunos da sua instituição, sempre com um **motivo** do reconhecimento.
- **Alunos** se cadastram informando a instituição, recebem as moedas, acompanham o extrato e as trocam por vantagens.
- **Empresas parceiras** se cadastram e oferecem vantagens (produtos ou descontos) com foto, descrição e custo em moedas.
- **Administrador** faz os pré-cadastros (instituições e professores).

O contexto é **acadêmico**: o sistema foi desenvolvido em três releases ao longo da disciplina, cada uma com código, modelagem (UML) e implantação. Ele pode ser usado por instituições de ensino que queiram incentivar o engajamento dos alunos em parceria com o comércio local.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação com JWT:** login por perfil (aluno, professor, empresa e administrador), com token assinado e autorização por recurso (`@PreAuthorize`). Cada usuário só acessa os próprios dados.
- 🎓 **Cadastro de Aluno:** com CPF, RG, endereço, curso e instituição de ensino.
- 🏢 **CRUD de Empresa Parceira:** cadastro, consulta, edição e exclusão.
- 🏫 **Instituições e professores pré-cadastrados:** carregados por `data.sql` e geridos pelo administrador.
- 🪙 **Envio de moedas:** o professor envia moedas a um aluno com motivo obrigatório, e o saldo é validado.
- 📄 **Extrato:** o professor vê os envios e o saldo, e o aluno vê as moedas recebidas, os resgates e o saldo.
- 🎁 **Cadastro de vantagens:** a empresa cadastra, edita e remove vantagens com descrição, foto e custo.
- 🛍️ **Resgate de vantagens:** o aluno troca moedas por uma vantagem, e o sistema debita o saldo e gera um **cupom com código único e QR Code**.
- 📨 **Notificações por e-mail (SMTP/Gmail):**
  - o professor recebe a confirmação do envio, e o aluno é avisado do recebimento;
  - no resgate, o aluno recebe o cupom, e a empresa recebe a conferência.
  - Os templates são em Thymeleaf, e uma falha no e-mail **não desfaz** o envio de moedas.
- ☁️ **Implantação em nuvem:** back-end e banco no Render e front-end na Vercel.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Linguagem:** HTML5, CSS3 e JavaScript (ES6+), sem framework
* **Organização:** uma página por perfil (`aluno.html`, `professor.html`, `empresa.html`, `admin.html`) e um script por página em `static/js`
* **Integração:** `config.js` escolhe a URL da API conforme o ambiente, e `auth.js` guarda o token JWT

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 21 (JDK)
* **Framework:** Spring Boot 4.1.1 (Web MVC, Data JPA, Validation, Mail, Thymeleaf)
* **Banco de Dados:** H2 em arquivo (desenvolvimento) e PostgreSQL (produção)
* **ORM:** Spring Data JPA / Hibernate
* **Autenticação:** Spring Security + OAuth2 Resource Server (JWT)
* **QR Code:** ZXing 3.5.3 (`core` e `javase`)
* **Build:** Maven (Maven Wrapper `./mvnw`)

### ⚙️ Infraestrutura & DevOps

* **Containerização:** Docker (build *multi-stage* com `maven:3.9-eclipse-temurin-21` e `eclipse-temurin:21-jre`)
* **Cloud:** Render (Web Service Docker + PostgreSQL, via Blueprint `render.yaml`) e Vercel (front-end estático, via `vercel.json`)
* **E-mail:** SMTP do Gmail com senha de app

---

## 🏗 Arquitetura

O sistema segue o padrão **MVC em camadas**. O back-end Spring Boot expõe uma **API REST** consumida pelo front-end estático:

```
Navegador (HTML/JS) -> fetch /api -> Controller -> Service -> Repository (JPA) -> Banco (H2 / PostgreSQL)
```

- **View** (`resources/static`): páginas HTML e scripts JavaScript que consomem a API. Os e-mails são renderizados com **Thymeleaf** (`resources/templates/email`).
- **Controller** (`controller/`): endpoints REST. Os controllers recebem e devolvem **DTOs** (`dto/`) e nunca acessam o banco diretamente.
- **Service** (`service/`): regras de negócio (saldo, envio de moedas, resgate, geração de cupom e QR Code, e-mails, tokens).
- **Repository** (`repository/`): interfaces `JpaRepository`, o único ponto de acesso a dados.
- **Model** (`model/`): entidades JPA do domínio.
- **Exception** (`exception/`): `GlobalExceptionHandler` centraliza o tratamento de erros e devolve um `ErrorResponse` padronizado.
- **Config** (`config/`): `SecurityConfig` (JWT, CORS, rotas públicas) e `AcessoUsuario` (regras de autorização como `ehOProprio` e `podeAlterarVantagem`).

**Padrões adotados:** Layered Architecture, Repository, Service Layer, DTO e tratamento centralizado de exceções.

### Estratégia de Acesso ao Banco de Dados

Usamos **ORM com Spring Data JPA** (Hibernate), com o acesso isolado na camada de repositório.

- **Entidades** (`model/`): cada classe persistente do diagrama de classes é uma `@Entity`, e os relacionamentos viram chaves estrangeiras via `@ManyToOne` / `@JoinColumn`.
- **Repositórios** (`repository/`): o Spring gera a implementação em tempo de execução, com CRUD (`save`, `findById`, `findAll`, `deleteById`) e consultas derivadas do nome do método (por exemplo, `existsByCpf`).
- **Herança de usuários:** `Usuario` é uma classe abstrata mapeada com `@Inheritance(strategy = JOINED)`. Os dados comuns (e-mail, login, senha) ficam na tabela `usuario`, e cada subtipo tem sua própria tabela com a mesma chave primária. Escolhemos `JOINED` porque mantém as tabelas normalizadas, sem colunas nulas, e garante e-mail e login únicos em todo o sistema.
- **Por que JPA:** elimina o SQL repetitivo, gera o esquema a partir das entidades (`ddl-auto=update`) e deixa o banco trocável. A migração de H2 para PostgreSQL exigiu apenas a dependência e o perfil `prod`.

### Diagramas

Os arquivos-fonte PlantUML ficam em [`Docs/Diagramas`](./Docs/Diagramas).

| Casos de Uso | Diagrama de Classes |
| :---: | :---: |
| <img src="./Docs/Diagramas/Caso%20de%20Uso.png" alt="Diagrama de Casos de Uso" width="380px"> | <img src="./Docs/Diagramas/Diagrama%20de%20Classes.png" alt="Diagrama de Classes" width="380px"> |
| **Diagrama de Componentes** | **Sequência Completa** |
| <img src="./Docs/Diagramas/diagrama-componentes.png" alt="Diagrama de Componentes" width="380px"> | <img src="./Docs/Diagramas/sequencia_00_completo.png" alt="Diagrama de Sequência Completo" width="380px"> |

Outros diagramas:
- **Sequência:** login, cadastro de aluno, cadastro de empresa e vantagem, pré-cadastros do admin, crédito semestral, envio de moedas, extrato e resgate (`Sequencia_01` a `Sequencia_08`).
- **Comunicação:** enviar moedas, resgatar vantagem e login (`Comunicacao_01` a `03`).
- **Implantação:** `Implantacao.puml`, com navegador, Vercel, Render (container com o `moeda.jar` e PostgreSQL) e SMTP do Gmail.
- **Modelo ER:** `der.puml`.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK 21** ou superior
* **Git**
* Não é preciso instalar Maven (o projeto usa o Maven Wrapper), Node.js nem SGBD (o H2 roda embutido)
* **Docker** é opcional, apenas para reproduzir a imagem de produção

---

### 🔑 Variáveis de Ambiente

Defina estas variáveis no sistema ou no painel do provedor. **Nunca versione senhas** no `application.properties`.

#### Back-end (Spring Boot)

| Variável | Descrição | Padrão / Exemplo |
| :--- | :--- | :--- |
| `PORT` | Porta da aplicação (o Render a define) | `8080` |
| `JWT_SECRET` | Chave HMAC para assinar os tokens (mínimo de 32 caracteres) | gerada automaticamente no Render |
| `JWT_EXPIRACAO_MINUTOS` | Validade do token, em minutos | `120` |
| `SMTP_HOST` | Servidor SMTP | `smtp.gmail.com` |
| `SMTP_PORT` | Porta SMTP | `587` |
| `SMTP_USERNAME` | Conta de e-mail remetente | `seu.email@gmail.com` |
| `SMTP_PASSWORD` | **Senha de app** do Gmail (não a senha normal da conta) | `xxxx xxxx xxxx xxxx` |
| `SMTP_AUTH` / `SMTP_STARTTLS_ENABLE` / `SMTP_STARTTLS_REQUIRED` | Opções do SMTP | `true` |
| `SMTP_FROM` | Remetente exibido | o valor de `SMTP_USERNAME` |
| `SPRING_PROFILES_ACTIVE` | Perfil ativo (`prod` usa PostgreSQL) | `prod` |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL (perfil `prod`) | preenchidas pelo `render.yaml` |

#### Front-end

O front-end não usa `.env`. A URL da API é decidida em `Codigo/src/main/resources/static/js/config.js`:
- em `*.vercel.app`, as chamadas vão para o back-end no Render (constante `BACKEND_RENDER`);
- em `localhost:8080` ou no próprio Render, as chamadas usam `/api` (mesma origem).

---

### 📦 Instalação de Dependências

```bash
git clone https://github.com/acmachado48/Lab03-LabDevSoft.git
cd Lab03-LabDevSoft/Codigo
./mvnw clean install        # Windows: mvnw.cmd clean install
```

---

### 💾 Banco de Dados

- **Desenvolvimento:** H2 em modo arquivo (`Codigo/data/moeda`). O esquema é criado pelo Hibernate, e o `data.sql` insere as instituições, os professores e os usuários de teste. Cada `INSERT` só roda se o registro ainda não existir.
- **Console do H2:** `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/moeda`, usuário `sa`, sem senha).
- **Produção:** PostgreSQL gerenciado pelo Render, configurado no perfil `prod` (`application-prod.properties`).

---

### ⚡ Como Executar a Aplicação

O back-end também serve o front-end, então **um único comando** sobe o sistema inteiro:

```bash
cd Codigo
./mvnw spring-boot:run
```

Acesse `http://localhost:8080`.

#### 🐳 Executar com Docker (imagem de produção)

```bash
cd Codigo
docker build -t moeda .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=default moeda
```

---

## 🚀 Deploy

| Parte | Serviço | Configuração |
|---|---|---|
| Front-end (HTML/JS estático) | Vercel | `vercel.json` (publica `Codigo/src/main/resources/static`) |
| Back-end (Spring Boot) | Render, Web Service Docker | `Codigo/Dockerfile` + `render.yaml` |
| Banco de dados | Render PostgreSQL | criado pelo `render.yaml`, perfil `prod` |

**1. Back-end no Render**
1. Em **New > Blueprint**, selecione este repositório. O `render.yaml` cria o serviço `moeda-api` e o banco `moeda-db`.
2. Preencha `SMTP_USERNAME` e `SMTP_PASSWORD` quando o painel pedir. O `JWT_SECRET` é gerado automaticamente.
3. A API fica disponível em `https://moeda-api-h4ht.onrender.com`. O serviço também serve o front-end nessa URL.

**2. Front-end na Vercel**
1. Em **Add New > Project**, importe este repositório e mantenha o *Root Directory* na raiz, porque o `vercel.json` aponta a pasta estática.
2. Se o serviço no Render tiver outra URL, ajuste `BACKEND_RENDER` em `static/js/config.js`.

---

## 📡 Endpoints da API

As rotas marcadas com 🔒 exigem o header `Authorization: Bearer <token>`.

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Login, que devolve o token JWT |
| `GET` | `/api/instituicoes` | Lista as instituições de ensino |
| `POST` | `/api/alunos` | Cadastra um aluno |
| `GET` | `/api/alunos`, `/api/alunos/{id}` 🔒 | Lista ou consulta alunos (o aluno só consulta a si mesmo) |
| `GET` | `/api/professores/{id}` 🔒 | Dados e saldo do professor |
| `POST` / `GET` / `PUT` / `DELETE` | `/api/empresas`, `/api/empresas/{id}` | CRUD de empresas parceiras |
| `POST` | `/api/transacoes` 🔒 | O professor envia moedas a um aluno |
| `GET` | `/api/transacoes/professor/{id}` 🔒 | Extrato do professor |
| `GET` | `/api/transacoes/aluno/{id}` 🔒 | Extrato do aluno |
| `POST` / `PUT` / `DELETE` | `/api/vantagens`, `/api/vantagens/{id}` 🔒 | A empresa gerencia as próprias vantagens |
| `GET` | `/api/vantagens`, `/api/vantagens/empresa/{id}` | Catálogo de vantagens |
| `POST` | `/api/resgates` 🔒 | O aluno resgata uma vantagem (gera o cupom e o QR Code) |
| `GET` | `/api/resgates/aluno/{id}` 🔒 | Resgates do aluno |

---

## 📂 Estrutura de Pastas

```
.
├── README.md                         # 📘 Documentação principal do projeto
├── render.yaml                       # ☁️ Blueprint do Render (API Docker + PostgreSQL)
├── vercel.json                       # ☁️ Publicação do front-end estático na Vercel
│
├── /Codigo                           # 💻 Aplicação Spring Boot
│   ├── Dockerfile                    # 🐳 Build multi-stage da imagem de produção
│   ├── pom.xml                       # 🛠️ Build e dependências (Maven)
│   ├── mvnw / mvnw.cmd               # ⚙️ Maven Wrapper
│   └── /src
│       ├── /main/java/br/edu/pucminas/moeda
│       │   ├── /config               # 🔐 Segurança (JWT, CORS) e regras de acesso
│       │   ├── /controller           # 🌐 Endpoints REST
│       │   ├── /dto                  # 📦 Objetos de entrada e saída da API
│       │   ├── /exception            # ⚠️ Exceções e handler global
│       │   ├── /model                # 🧱 Entidades JPA
│       │   ├── /repository           # 💾 Interfaces Spring Data JPA
│       │   └── /service              # 🧠 Regras de negócio, e-mail, QR Code e tokens
│       ├── /main/resources
│       │   ├── application.properties        # ⚙️ Configuração (desenvolvimento, H2)
│       │   ├── application-prod.properties   # ☁️ Configuração de produção (PostgreSQL)
│       │   ├── data.sql              # 🌱 Dados iniciais
│       │   ├── /static               # 🎨 Front-end (HTML, CSS e JS)
│       │   └── /templates/email      # ✉️ Templates Thymeleaf dos e-mails
│       └── /test/java                # 🧪 Testes
│
└── /Docs                             # 📚 Documentação
    ├── historias-de-usuario.md       # 📝 Histórias de usuário
    ├── /Diagramas                    # 📐 Diagramas UML e ER (PlantUML + imagens)
    └── /Contribuição                 # 👥 Registro de contribuição por integrante e sprint
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

> [!NOTE]
> Adicione aqui os prints ou GIFs das telas principais: login, painel do professor (envio de moedas e extrato), painel do aluno (catálogo e resgate com QR Code) e painel da empresa (cadastro de vantagens).

| Login | Painel do Professor |
| :---: | :---: |
| _[print]_ | _[print]_ |
| **Catálogo e Resgate (Aluno)** | **E-mail do Cupom com QR Code** |
| _[print]_ | _[print]_ |

### 💻 Exemplo de uso da API (cURL)

```bash
# Login como professor
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login": "carlos.silva", "senha": "123456"}'

# Envio de moedas (use o token devolvido no login)
curl -X POST http://localhost:8080/api/transacoes \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"professorId": 1, "alunoId": 1, "valor": 50, "motivo": "Participação na aula"}'
```

---

## 🧪 Testes

```bash
cd Codigo
./mvnw test
```

*Ferramentas utilizadas: JUnit 5 e Spring Boot Test.*

| Classe de teste | O que verifica |
| :--- | :--- |
| `MoedaApplicationTests` | Inicialização do contexto Spring |
| `QrCodeServiceTests` | Geração do QR Code do cupom |
| `EmailResgateServiceTests` | Montagem e envio dos e-mails de resgate |

---

## 🔗 Documentações utilizadas

* 📖 **Back-end:** [Documentação Oficial do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Persistência:** [**Spring Data JPA**](https://docs.spring.io/spring-data/jpa/reference/)
* 📖 **Segurança:** [**Spring Security** — OAuth2 Resource Server (JWT)](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
* 📖 **E-mail:** [**Thymeleaf**](https://www.thymeleaf.org/documentation.html) e [Senhas de app do Google](https://support.google.com/accounts/answer/185833)
* 📖 **QR Code:** [**ZXing**](https://github.com/zxing/zxing)
* 📖 **Deploy:** [**Render** Blueprints](https://render.com/docs/infrastructure-as-code) e [**Vercel**](https://vercel.com/docs)
* 📖 **Modelagem:** [**PlantUML**](https://plantuml.com/)
* 📖 **Guia de Estilo:** [**Conventional Commits**](https://www.conventionalcommits.org/pt-br/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| Ana Carolina Machado | <div align="center"><img src="https://github.com/acmachado48.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/acmachado48"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/_[usuario]_"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:accmachado5@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |
| Marcos Paulo da Silva Laine | <div align="center"><img src="https://github.com/MarcosLaine.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/MarcosLaine"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/_[usuario]_"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:marcospslaine@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

---

## 🤝 Contribuição

1. Faça um `fork` do projeto.
2. Crie uma branch para sua feature (`git checkout -b feat/minha-feature`).
3. Faça commit das suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`), **seguindo o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)**.
4. Faça o `push` para a branch (`git push origin feat/minha-feature`).
5. Abra um **Pull Request (PR)** descrevendo a mudança.

> [!IMPORTANT]
> 📝 O registro das contribuições de cada integrante por sprint fica em [`Docs/Contribuição`](./Docs/Contribuição).

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, pela estrutura acadêmica e pelo fomento à inovação e às boas práticas de engenharia.
* **Prof. Cristiano de Macêdo Neto** - Pela orientação durante o Laboratório de Desenvolvimento de Software.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelo template de documentação utilizado neste README.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](https://opensource.org/licenses/MIT)**.

---
