# Lab03-LabDevSoft

Sistema de Moeda Estudantil.

## Como executar

Pré-requisito: JDK 21 ou superior.

```bash
cd Codigo
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. O console do banco fica em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/moeda`, usuário `sa`, sem senha).

## Configuração de email

O envio de emails de transações usa SMTP. Configure `SMTP_HOST`, `SMTP_PORT`,
`SMTP_USERNAME`, `SMTP_PASSWORD` e, quando necessário, `SMTP_AUTH` e
`SMTP_STARTTLS_ENABLE` e `SMTP_STARTTLS_REQUIRED` no ambiente antes de iniciar
a aplicação. Para Gmail, os padrões são `smtp.gmail.com`, porta `587` e
autenticação com STARTTLS. Use uma senha de app em `SMTP_PASSWORD`, não a senha
normal da conta. O remetente pode ser definido com `SMTP_FROM` e, por padrão,
usa o endereço configurado em `SMTP_USERNAME`. Não armazene a senha SMTP nos
arquivos do projeto.

## Estrutura do código (MVC em camadas)

```
Codigo/src/main/java/br/edu/pucminas/coin/
├── model/        Entidades JPA (mapeadas para as tabelas)
├── repository/   Interfaces Spring Data JPA (acesso a dados)
├── service/      Regras de negócio
├── controller/   Endpoints REST
├── dto/          Objetos de entrada e saída da API
└── config/       Configurações
Codigo/src/main/resources/static/   Front-end (HTML + JavaScript)
```

## Estratégia de acesso ao banco de dados

Usamos **ORM com Spring Data JPA** (Hibernate como implementação), com o acesso isolado em uma **camada de repositório**.

- **Entidades** (`model/`): cada classe persistente do diagrama de classes é uma `@Entity`. Os relacionamentos viram chaves estrangeiras via `@ManyToOne` / `@JoinColumn`.
- **Repositórios** (`repository/`): interfaces que estendem `JpaRepository`. O Spring gera a implementação em tempo de execução, com os métodos de CRUD (`save`, `findById`, `findAll`, `deleteById`) e consultas derivadas do nome do método (ex.: `existsByCpf`).
- **Serviços** (`service/`): são os únicos que usam os repositórios. Os controllers nunca acessam o banco diretamente.

**Herança de usuários:** `Usuario` é uma classe abstrata mapeada com `@Inheritance(strategy = JOINED)`. Os dados comuns (email, login, senha) ficam na tabela `usuario`, e cada subtipo (`aluno`, `empresa_parceira`, ...) tem sua própria tabela, com a mesma chave primária apontando para `usuario`. Escolhemos `JOINED` porque mantém as tabelas normalizadas, sem colunas nulas de outros subtipos, e garante email/login únicos no sistema todo.

**Por que JPA:** elimina o SQL repetitivo de CRUD, gera o esquema a partir das entidades (`ddl-auto=update`) e deixa o banco trocável. Para migrar de H2 para PostgreSQL basta trocar a dependência e a URL em `application.properties`.

**Banco:** H2 em modo arquivo (`Codigo/data/`), para que nenhum integrante precise instalar um SGBD.

## Diagramas da Release 3

Arquivos PlantUML em `Docs/Diagramas/`:

- **Diagrama de Comunicação**: `Comunicacao_01_Enviar_Moedas.puml`, `Comunicacao_02_Resgatar_Vantagem.puml`, `Comunicacao_03_Login.puml`. Mostram os objetos que colaboram em cada caso de uso e as mensagens numeradas trocadas entre eles (complementam os diagramas de sequência).
- **Diagrama de Implantação**: `Implantacao.puml`. Mostra os nós físicos: navegador, Vercel (front-end), Render (container Docker com o `moeda.jar` e PostgreSQL gerenciado) e o servidor SMTP do Gmail.

## Implantação em nuvem

| Parte | Serviço | Configuração |
|---|---|---|
| Front-end (HTML/JS estático) | Vercel | `vercel.json` (publica `Codigo/src/main/resources/static`) |
| Back-end (Spring Boot) | Render, Web Service Docker | `Codigo/Dockerfile` + `render.yaml` |
| Banco de dados | Render PostgreSQL | criado pelo `render.yaml`, perfil `prod` (`application-prod.properties`) |

### 1. Back-end no Render

1. No Render: **New > Blueprint** e selecione este repositório. O `render.yaml` cria o serviço `moeda-api` e o banco `moeda-db`.
2. Preencha `SMTP_USERNAME` e `SMTP_PASSWORD` (senha de app do Gmail) quando o painel pedir. `JWT_SECRET` é gerado automaticamente.
3. Ao final, a API fica em `https://moeda-api-h4ht.onrender.com` (o próprio serviço também serve o front-end nessa URL).

### 2. Front-end na Vercel

1. Na Vercel: **Add New > Project**, importe este repositório e mantenha o *Root Directory* na raiz (o `vercel.json` aponta a pasta estática).
2. Se o serviço no Render tiver outra URL, ajuste `BACKEND_RENDER` em `Codigo/src/main/resources/static/js/config.js`.

O `config.js` decide a URL da API: em `*.vercel.app` chama o Render; em `localhost:8080` ou no próprio Render usa `/api` (mesma origem).

### URLs públicas

- Front-end: `https://labdevsoft.vercel.app`
- Back-end: `https://moeda-api-h4ht.onrender.com`

Usuários de teste (senha `123456`): `carlos.silva` (professor), `joao.aluno` (aluno), `admin` (administrador).

> No plano gratuito do Render o serviço "dorme" após 15 min sem acesso; a primeira requisição pode levar ~1 min.
