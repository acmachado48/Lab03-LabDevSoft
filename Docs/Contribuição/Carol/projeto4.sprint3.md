## Atividades realizadas

Nesta sprint eu elaborei os diagramas de comunicação e de implantação e coloquei a aplicação no ar na nuvem.

- Modelagem de 3 diagramas de comunicação em PlantUML: envio de moedas, resgate de vantagem e login com JWT.
- Modelagem do diagrama de implantação em PlantUML, com front-end na Vercel, back-end e banco PostgreSQL no Render e o servidor SMTP.
- Preparação do projeto para a nuvem: `Dockerfile`, perfil de produção com PostgreSQL, `render.yaml`, `vercel.json` e URL da API configurável no front-end (`config.js`).
- Implantação do back-end no Render e do front-end na Vercel (https://labdevsoft.vercel.app).
- Correção do envio de moedas na nuvem: a falha no envio de e-mail desfazia a transação; agora o e-mail é enviado em segundo plano e a falha apenas é registrada no log.
- Remoção da senha SMTP que estava fixa no `application.properties`.

## Nota de Transparência sobre o Uso de IA

Utilizei a ferramenta de Inteligência Artificial **Claude (Anthropic)** como apoio às seguintes etapas:

- Elaboração inicial do código PlantUML dos diagramas de comunicação e de implantação a partir do código do sistema.
- Configuração dos arquivos de implantação (Docker, Render e Vercel) e diagnóstico dos erros encontrados no deploy.

Todo o conteúdo gerado foi revisado, testado localmente e na nuvem e validado por mim antes de ser incorporado à entrega.
