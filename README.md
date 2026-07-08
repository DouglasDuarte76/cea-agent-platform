# AgentOps CEA

Plataforma de agentes de IA para atendimento de pós-venda — protótipo técnico
desenvolvido como demonstração para a vaga de **Engenheiro(a) de Agentes de
IA** na C&A.

## Hipótese de produto

A vaga descreve, em detalhe, a construção de um **framework de avaliação de
agentes** (golden sets, LLM-as-judge, regressão, A/B de prompts) e a operação
confiável desses agentes em produção (guardrails, observabilidade, FinOps).
Isso é o núcleo do trabalho, não um detalhe — então o produto mais plausível
não é "mais um chatbot", é a *plataforma* que permite a C&A colocar agentes em
produção com segurança e decidir, com dados, se uma nova versão pode ir ao ar.

Escolhi como caso de uso concreto um **agente de pós-venda**: status de
pedido e elegibilidade de troca/devolução — alto volume, baixo risco, e um
excelente caso de teste para toda a esteira de avaliação e guardrails, porque
as respostas certas são objetivamente verificáveis contra um sistema de
pedidos real.

## Arquitetura — 3 microsserviços + frontend

```
┌────────────┐      REST       ┌──────────────────────┐
│  frontend  │ ──────────────▶ │  agent-orchestrator   │
│ (chat +    │                 │  (o "agente" em si)   │
│  console)  │ ◀────────────── │                       │
└────────────┘                 │  Redis  ── sessão     │
                                │  MongoDB ── transcript│
                                │  Kafka  ── eventos ───┼──┐
                                └──────────┬────────────┘  │
                                            │ REST          │
                                            ▼               │
                                  ┌──────────────────┐      │
                                  │  order-service    │      │
                                  │  PostgreSQL        │      │
                                  └──────────────────┘      │
                                                             ▼
                                                  ┌──────────────────────┐
                                                  │    eval-service       │
                                                  │  golden set + judge   │
                                                  │  FinOps (consumer)    │
                                                  │  MongoDB + JWT        │
                                                  └──────────────────────┘
```

### `order-service`
Fonte da verdade de pedidos. Spring Boot + PostgreSQL + Flyway. Simples de
propósito: existe para o agente ter algo real para consultar, e para a
avaliação ter algo real contra o que verificar.

### `agent-orchestrator`
O agente propriamente dito:
- **`LlmClient`** — abstração do "cérebro" do agente. Implementação ativa por
  padrão é `MockLlmClient` (roteamento determinístico por padrão textual),
  para que o pipeline inteiro rode sem depender de credenciais de nuvem.
  `BedrockLlmClient` é um esqueleto documentado — trocar
  `agent.llm.provider=bedrock` e seguir o passo a passo no javadoc da classe
  ativa a integração real com Spring AI + Amazon Bedrock.
- **Tools** (`AgentTool`) — `consultar_status_pedido` e
  `verificar_elegibilidade_troca`, chamando `order-service` via WebClient.
  É o padrão de function-calling: o "modelo" decide qual tool chamar, o
  orquestrador executa.
- **Guardrails** (`GuardrailService`) — mascaramento de PII (CPF, e-mail) e
  uma checagem anti-alucinação: se uma tool foi chamada com sucesso, a
  resposta final precisa estar ancorada no resultado real dela.
- **Memória** — MongoDB guarda o transcript completo e durável; Redis guarda
  o contexto recente da sessão (TTL configurável) para não reconstruir tudo
  do zero a cada turno.
- **Eventos** — cada turno publica um `AgentEvent` no Kafka (`agent.events`),
  consumido pelo `eval-service` para FinOps.
- **Observabilidade** — Micrometer + OpenTelemetry (trace bridge), health
  checks via Actuator, `@Observed` nas tools.

### `eval-service`
- **Golden set** (`goldenset/golden-set.json`) — 5 casos versionados no Git,
  cobrindo status, troca dentro/fora do prazo, saudação sem contexto e pedido
  cancelado.
- **LLM-as-judge** (`LlmJudge` / `KeywordLlmJudge`) — interface pronta para
  trocar por uma chamada real a um LLM avaliador; a implementação ativa usa
  um critério determinístico (tool esperada + palavras-chave) para rodar sem
  depender de API externa.
- **`EvalRunner`** — executa o golden set inteiro contra o
  `agent-orchestrator` e persiste o resultado versionado por
  `promptVersion` — comparar dois runs com prompts diferentes é o mecanismo
  de A/B testing e de regressão de comportamento citados na vaga.
- **FinOps** — `CostTrackingConsumer` ouve `agent.events` e acumula tokens
  por modelo/dia; `CostController` expõe custo estimado em USD.
- **Segurança** — JWT (HS256) protegendo `/api/v1/eval/**` e
  `/api/v1/cost/**`; login hardcoded de demonstração
  (usuário `ops` / senha `cea-eval-2026`, configurável via env vars).

### `frontend`
React + TypeScript, duas visões:
- **Chat** — conversa com o agente, mostrando qual tool foi chamada e quais
  guardrails dispararam em cada turno (rastreabilidade citada na vaga).
- **Console** — login, dispara novos runs do golden set, mostra o histórico
  de runs com uma barra de confiança (elemento visual de assinatura, estilo
  traço de instrumento de laboratório) e o resumo de custo por modelo/dia.

## Mapeamento vaga → implementação

| Requisito da vaga | Onde está |
|---|---|
| Java + Spring (Boot/Web/Data/Cloud) | Os 3 serviços |
| Microsserviços e sistemas distribuídos | 3 serviços independentes, comunicação via REST + Kafka |
| Docker | Dockerfile em cada serviço + `docker-compose.yml` |
| Kubernetes | `k8s/` (manifest de referência + README explicando o que falta para produção) |
| SQL + NoSQL | PostgreSQL (`order-service`) + MongoDB (transcript, eval runs, custo) |
| Mensageria assíncrona | Kafka (`agent.events`), broker Redpanda em dev |
| Testes automatizados | JUnit 5 + Mockito + AssertJ nos 3 serviços |
| CI/CD | GitHub Actions — build/test matriz dos 3 serviços + frontend, build de imagens |
| Estrutura de dados / concorrência / OO / design patterns | Strategy (`LlmClient`), Registry (`toolsByName`), records imutáveis, `WebClient` reativo |
| REST/JSON | Todos os endpoints |
| Agentes de IA (Spring AI / Bedrock) | `LlmClient` + `BedrockLlmClient` (esqueleto documentado) |
| Avaliação de agentes | `eval-service` inteiro — golden set, judge, runs versionados |
| Guardrails / anti-alucinação / observabilidade | `GuardrailService`, `PiiRedactor`, tracing OTel |
| Governança de prompt / versionamento | `promptVersion` em cada `EvalRunResult` |
| FinOps de IA | `CostTrackingConsumer` + `CostController` |
| Cache (Redis) | `SessionCacheService` |
| Observabilidade (OTel) | `micrometer-tracing-bridge-otel` nos 3 serviços |
| CI/CD com deploy canário/blue-green | Documentado em `k8s/README.md` como próximo passo (Argo Rollouts) |
| Terraform | **Não implementado** — fora do escopo desta demonstração |
| Swagger/OpenAPI | springdoc em todos os serviços (`/swagger-ui.html`) |
| OWASP / OAuth2 / JWT | JWT no `eval-service` |
| SonarQube | **Não configurado** — próximo passo natural do pipeline CI |

## Como rodar localmente

```bash
docker compose up --build
```

- `order-service`: http://localhost:8081/swagger-ui.html
- `agent-orchestrator`: http://localhost:8082/swagger-ui.html
- `eval-service`: http://localhost:8083/swagger-ui.html
- Frontend: http://localhost:5174

Login do console: usuário `ops`, senha `cea-eval-2026`.

Para rodar os serviços Java direto da IDE (IntelliJ) contra a infra em
Docker, suba só a infra:
```bash
docker compose up -d postgres mongo redis redpanda
```
Os `application.yml` já apontam para `localhost` por padrão nesse cenário.

## Testes

```bash
cd order-service && ./mvnw verify
cd agent-orchestrator && ./mvnw verify
cd eval-service && ./mvnw verify
```

## Roadmap realista para produção

- Trocar `MockLlmClient` por `BedrockLlmClient` real (Spring AI + Bedrock)
- LLM-as-judge real (chamar um modelo avaliador em vez do critério por keyword)
- Golden set administrável via console, não só arquivo no Git
- Dead-letter topic para eventos Kafka que falham no consumer
- Terraform para a infra AWS (VPC, RDS, DocumentDB, MSK, ECS/EKS)
- SonarQube no pipeline de CI
- Deploy canário via Argo Rollouts com rollback automático por métrica de
  guardrail (ex: taxa de `HALLUCINATION_RISK` acima de um limiar)
