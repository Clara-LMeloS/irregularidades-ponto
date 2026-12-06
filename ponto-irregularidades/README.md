# Detecção de Irregularidades em Registro de Ponto

**Equipe 10 - #ElasTech (PagBank + SoulCode)**

Sistema de registro de ponto com colaboradores, batidas e regras de jornada de trabalho. Um **modelo de machine learning** identifica registros com indícios de irregularidade, e a **assistente virtual Clara** responde dúvidas de colaboradores e gestores sobre registros e jornada.

> TODO (Pessoa 6): completar a descrição do problema, colocar a imagem da arquitetura e os prints.

## Integrantes

| Nome | Frente | GitHub |
|---|---|---|
| Integrante 1 | Base, infra e integração | @usuario |
| Integrante 2 | Entidades e CRUD | @usuario |
| Integrante 3 | Registro de ponto e regras de negócio | @usuario |
| Integrante 4 | Assistente IA (Spring AI + Groq) | @usuario |
| Integrante 5 | Machine learning | @usuario |
| Integrante 6 | Documentação, slides e front | @usuario |

## Tecnologias

- Java 21, Spring Boot 3.5, Spring Data JPA, Bean Validation
- PostgreSQL 16 (Docker); H2 como alternativa sem Docker
- Spring AI 1.1 (starter OpenAI apontando para o Groq, modelo `llama-3.3-70b-versatile`)
- Swagger (springdoc-openapi)
- Python 3.11, pandas, scikit-learn, joblib, FastAPI
- JUnit 5 + Mockito

## Arquitetura

```
Swagger / Front -> Controller + DTO -> Service + regras -> Repository (JPA) -> PostgreSQL
                                      |
                                      +-> Spring AI (ChatClient + memória + @Tool) -> Groq
                                      +-> API de ML (FastAPI + .joblib)        [opcional]
```

```
backend/src/main/java/br/com/equipe10/ponto/
├── ai/           assistente virtual (config, service, tools)
├── config/       Swagger
├── controller/   endpoints REST
├── dto/          objetos de entrada e saída (records)
├── exception/    exceções + GlobalExceptionHandler
├── model/        entidades JPA e enums
├── repository/   acesso ao banco
└── service/      regras de negócio
ml/
├── notebooks/treino_modelo.ipynb
├── data/         dataset sintético gerado pelo notebook
├── models/       modelo_irregularidade.joblib
└── api/app.py    API do modelo (opcional)
```

## Entidades

- **Colaborador**: nome, matrícula, CPF, e-mail, cargo, departamento, ativo, jornada
- **Jornada**: horários, carga horária, intervalo mínimo, tolerância
- **RegistroPonto**: cada batida (ENTRADA, SAIDA_INTERVALO, RETORNO_INTERVALO, SAIDA), origem, status, score de risco
- **Ocorrencia**: irregularidade detectada (por regra ou por ML)

## Regras de negócio

| # | Regra | Tipo | Status |
|---|---|---|---|
| RN01 | Matrícula e CPF são únicos | bloqueia | ✅ |
| RN02 | Colaborador inativo não registra ponto | bloqueia | ✅ |
| RN03 | Batida não pode ser no futuro | bloqueia | ✅ |
| RN04 | Sequência válida: ENTRADA → SAIDA_INTERVALO → RETORNO_INTERVALO → SAIDA | bloqueia | ✅ |
| RN05 | Batida duplicada (menos de 2 min da anterior) | bloqueia | ✅ |
| RN06 | Intervalo abaixo do mínimo (CLT art. 71) | gera ocorrência | ✅ |
| RN07 | Interjornada menor que 11h (CLT art. 66) | gera ocorrência | ⏳ |
| RN08 | Mais de 2h extras no dia (CLT art. 59) | gera ocorrência | ⏳ |
| RN09 | Atraso acima da tolerância (CLT art. 58 §1º) | gera ocorrência | ⏳ |
| RN10 | Ajuste manual exige justificativa | bloqueia | ✅ |

## Como rodar

### Pré-requisitos
JDK 21, Git, Docker Desktop e Python 3.11. Maven **não** precisa ser instalado, porque o projeto usa o Maven Wrapper (`mvnw`).

### 1. Banco de dados
Na raiz do repositório:
```powershell
docker compose up -d
```

### 2. Chave do Groq (NUNCA commitar)
Crie sua chave em https://console.groq.com/keys e defina a variável de ambiente.

PowerShell (vale só para a janela atual do terminal):
```powershell
$env:GROQ_API_KEY="sua_chave_aqui"
```
No IntelliJ: *Run > Edit Configurations > Environment variables* → `GROQ_API_KEY=sua_chave_aqui`.

### 3. Backend
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
- Swagger: http://localhost:8080/swagger-ui.html

**Sem Docker?** Use o perfil H2 (banco salvo em arquivo):
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

### 4. Testes
```powershell
.\mvnw.cmd test
```

### 5. Machine learning
```powershell
cd ml
python -m venv .venv
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
jupyter notebook notebooks/treino_modelo.ipynb
```
Rode todas as células para gerar `data/jornadas_sinteticas.csv` e `models/modelo_irregularidade.joblib`.

API do modelo (opcional):
```powershell
uvicorn api.app:app --port 8000 --reload
```
Documentação: http://localhost:8000/docs

## Exemplos de uso

Criar colaborador: `POST /api/colaboradores`
```json
{ "nome": "Ana Souza", "matricula": "A001", "cpf": "12345678901", "email": "ana@empresa.com", "cargo": "Analista", "departamento": "TI" }
```

Bater ponto: `POST /api/registros`
```json
{ "colaboradorId": 1, "tipo": "ENTRADA" }
```

Erro de regra (HTTP 422):
```json
{ "status": 422, "mensagem": "A jornada de hoje já foi encerrada com uma SAIDA.", "detalhes": [], "timestamp": "..." }
```

Conversar com a assistente: `POST /api/chat`
```json
{ "conversationId": "ana-1", "mensagem": "Oi, sou a Ana, matrícula A001. Tenho alguma irregularidade aberta?" }
```

## Fluxo de trabalho da equipe

1. Pegue uma issue no GitHub Projects e mova para "Em andamento".
2. `git checkout develop` e depois `git pull`.
3. `git checkout -b feature/nome-da-tarefa`
4. Faça commits pequenos: `feat: ...`, `fix: ...`, `test: ...`, `docs: ...`
5. `git push -u origin feature/nome-da-tarefa` e abra um Pull Request para `develop`.
6. Outra integrante revisa e aprova; depois o PR é mesclado.

## Segurança
- A chave do Groq fica **somente** na variável de ambiente `GROQ_API_KEY`.
- `.env` está no `.gitignore`; use o `.env.example` como modelo.
- Se uma chave for commitada por engano: **revogue a chave no console do Groq imediatamente**.
