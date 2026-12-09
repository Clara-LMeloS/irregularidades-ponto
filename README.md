# Detecção de Irregularidades em Registro de Ponto

**Equipe 10 - #ElasTech (PagBank + SoulCode)**

Sistema de registro de ponto com colaboradores, jornadas e batidas. Regras baseadas na CLT e um **modelo de machine learning** apontam registros com indício de irregularidade, e uma **assistente virtual** com IA responde dúvidas de gestores e colaboradores sobre o ponto.

## O problema

Erros e fraudes no ponto (atrasos escondidos por ajustes manuais, intervalos curtos, horas extras acima do limite, descanso insuficiente entre jornadas) costumam ser descobertos só no fechamento da folha, quando já viraram passivo trabalhista. Conferir tudo à mão é lento e depende de quem confere.

O sistema detecta esses casos **no momento da batida** e os registra como **ocorrências** para o RH revisar. Uma ocorrência é um indício, e não uma acusação: quem decide é uma pessoa.

## Integrantes

| Integrante | Frente |
|---|---|
| [Clara](https://github.com/Clara-LMeloS) | Base do projeto, infraestrutura, erros, regras RN06 a RN09 e vídeo |
| [Júlia](https://github.com/juliamenger) | Colaborador e Jornada (CRUD) |
| [Isabela](https://github.com/isabela-molas) | Registro de ponto e regras de negócio |
| [Ana](https://github.com/anaeuz) | Assistente IA (Spring AI + Groq) e integração do front com a API |
| [Sofia](https://github.com/sofiabrsd-debug) | Machine learning |
| [Mary](https://github.com/Maryzix) | Documentação, slides, front e segurança (JWT) |

## Tecnologias

- **Backend:** Java 21, Spring Boot 3.5, Spring Data JPA, Bean Validation, Spring Security com JWT
- **Banco:** H2, salvo em arquivo (não precisa instalar nada)
- **IA:** Spring AI 1.1 com o Groq, modelo `openai/gpt-oss-120b`
- **Machine learning:** Python 3.11, pandas, scikit-learn, joblib e FastAPI
- **Front:** HTML, CSS e JavaScript puros
- **Documentação da API:** Swagger (springdoc-openapi)
- **Testes:** JUnit 5 e Mockito

## Arquitetura

```
Front (HTML/JS) ─┐
                 ├─> Spring Security (JWT) -> Controller + DTO -> Service + regras -> Repository (JPA) -> H2
Swagger ─────────┘                                                  │
                                                                    ├─> Spring AI (ChatClient + memória + @Tool) -> Groq
                                                                    └─> API de ML (FastAPI + .joblib)   [opcional]
```

```
ponto-irregularidades/
├── backend/src/main/java/br/com/equipe10/ponto/
│   ├── ai/           assistente virtual (configuração, serviço e consultas @Tool)
│   ├── config/       Swagger e dados iniciais
│   ├── controller/   endpoints REST
│   ├── dto/          objetos de entrada e saída (records)
│   ├── exception/    exceções e GlobalExceptionHandler
│   ├── ml/           cliente da API de machine learning
│   ├── model/        entidades JPA e enums
│   ├── repository/   acesso ao banco
│   ├── security/     login, JWT e perfis
│   └── service/      regras de negócio
├── frontend/         telas (index.html, css, js)
├── ml/
│   ├── notebooks/treino_modelo.ipynb
│   ├── data/         dataset sintético
│   ├── models/       modelo_irregularidade.joblib (já treinado)
│   └── api/app.py    API do modelo
└── scripts/          roteiro de perguntas para testar a assistente
```

## Entidades

- **Colaborador:** nome, matrícula, CPF, e-mail, cargo, departamento, ativo e jornada
- **Jornada:** horários de entrada e saída, carga diária, intervalo mínimo e tolerância de atraso
- **RegistroPonto:** cada batida (ENTRADA, SAIDA_INTERVALO, RETORNO_INTERVALO, SAIDA), com origem, status e score de risco
- **Ocorrencia:** irregularidade detectada por regra ou pelo modelo de ML

## Regras de negócio

| # | Regra | Tipo |
|---|---|---|
| RN01 | Matrícula e CPF são únicos | bloqueia |
| RN02 | Colaborador inativo não registra ponto | bloqueia |
| RN03 | Batida não pode ser no futuro | bloqueia |
| RN04 | Sequência válida: ENTRADA → SAIDA_INTERVALO → RETORNO_INTERVALO → SAIDA | bloqueia |
| RN05 | Batida duplicada (menos de 2 min da anterior) | bloqueia |
| RN06 | Intervalo abaixo do mínimo (CLT art. 71) | gera ocorrência |
| RN07 | Menos de 11h de descanso entre jornadas (CLT art. 66) | gera ocorrência |
| RN08 | Mais de 2h extras no dia (CLT art. 59) | gera ocorrência |
| RN09 | Atraso acima da tolerância (CLT art. 58 §1º) | gera ocorrência |
| RN10 | Ajuste manual exige justificativa | bloqueia |

Na batida de **SAIDA**, o sistema também envia o dia ao modelo de ML. Se o modelo apontar um padrão suspeito, a batida vira `SUSPEITO` e nasce uma ocorrência `PADRAO_SUSPEITO_ML`.

## Perfis de acesso

| Perfil | O que pode fazer |
|---|---|
| **EMPRESA** (admin) | Cadastrar jornadas e colaboradores, criar o login dos funcionários, ver todas as batidas e ocorrências, lançar batidas com data, hora e justificativa (entram como ajuste manual), resolver ocorrências pela API e conversar com a assistente |
| **FUNCIONARIO** | Bater o próprio ponto (sempre no horário atual), ver as próprias batidas e ocorrências e conversar com a assistente sobre o próprio ponto |

O login de funcionário **só pode ser criado pelo admin**. Não existe cadastro aberto.

## Como rodar

### Pré-requisitos

- **JDK 21.** O Maven não precisa ser instalado: o projeto usa o Maven Wrapper (`mvnw`).
- **Python 3.11**, para o front e para o ML.
- **Chave do Groq**, criada gratuitamente em https://console.groq.com/keys.

### 1. Variáveis de ambiente

O backend **não inicia** sem estas variáveis:

| Variável | Para que serve | Regras |
|---|---|---|
| `GROQ_API_KEY` | Chave da assistente virtual | Começa com `gsk_` |
| `JWT_SECRET` | Assina os tokens de login | Base64 com pelo menos 32 bytes |
| `ADMIN_USERNAME` | Usuário do admin (perfil EMPRESA) | Até 100 caracteres |
| `ADMIN_PASSWORD` | Senha do admin | De 12 a 72 bytes |

O admin é criado **só na primeira vez** que o sistema sobe com o banco vazio. Se você mudar `ADMIN_PASSWORD` depois, a senha antiga continua valendo até apagar a pasta `data`.

**No IntelliJ:** *Run > Edit Configurations > Environment variables*:
```
GROQ_API_KEY=sua_chave;JWT_SECRET=seu_segredo;ADMIN_USERNAME=admin;ADMIN_PASSWORD=uma-senha-longa-123
```

**No PowerShell** (vale só para a janela aberta):
```powershell
$env:GROQ_API_KEY="sua_chave"
$env:JWT_SECRET=[Convert]::ToBase64String([byte[]](1..32 | ForEach-Object { Get-Random -Maximum 256 }))
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="uma-senha-longa-123"
```

**No Linux ou Mac** (vale só para o terminal aberto):
```bash
read -rs GROQ_API_KEY   # cole a chave e aperte Enter; ela não aparece
export GROQ_API_KEY JWT_SECRET=$(openssl rand -base64 32) ADMIN_USERNAME=admin ADMIN_PASSWORD=uma-senha-longa-123
```

### 2. Backend

```powershell
cd ponto-irregularidades/backend
.\mvnw.cmd spring-boot:run      # Windows
bash mvnw spring-boot:run       # Linux ou Mac
```

Quando aparecer `Started PontoApplication`, o Swagger estará em http://localhost:8080/swagger-ui.html.

O banco H2 é criado sozinho, na pasta `data` dentro da pasta de onde o sistema foi iniciado. Ela não vai para o GitHub. **Para começar do zero, pare o sistema e apague essa pasta.** Com o banco vazio, o sistema cria uma jornada padrão (8h às 17h) e duas colaboradoras de exemplo (matrículas 0812 e 0712).

### 3. Front

Em outro terminal:
```powershell
cd ponto-irregularidades/frontend
python -m http.server 5500
```
Acesse **http://localhost:5500**.

Não abra o `index.html` com dois cliques: o navegador bloqueia as chamadas à API. Se o backend estiver desligado, o front entra no **modo de demonstração**, com dados de exemplo e respostas prontas da assistente.

### 4. Machine learning (opcional)

O modelo já treinado está em `ml/models`. Para ligar a API dele:
```powershell
cd ponto-irregularidades/ml
python -m venv .venv
.venv\Scripts\Activate.ps1        # Windows
source .venv/bin/activate         # Linux ou Mac
pip install -r requirements.txt
uvicorn api.app:app --port 8000
```
Documentação: http://localhost:8000/docs. Para treinar de novo, rode todas as células de `notebooks/treino_modelo.ipynb`.

Com a API de ML desligada, o ponto é registrado normalmente, só que sem score de risco.

### 5. Testes

```powershell
cd ponto-irregularidades/backend
.\mvnw.cmd test       # Windows
bash mvnw test        # Linux ou Mac
```
São 79 testes. Dois ficam desligados de propósito, porque cobrem limitações conhecidas.

## Primeiro uso

1. No front, escolha **Empresa** e entre com `ADMIN_USERNAME` e `ADMIN_PASSWORD`.
2. Em **Colaboradores**, cadastre uma pessoa (ou use as duas de exemplo).
3. Crie o login dela pelo Swagger:
   1. Em `POST /api/auth/login`, envie `{ "username": "admin", "senha": "sua-senha" }` e copie o `token`.
   2. Clique em **Authorize**, no topo, e cole o token.
   3. Em `POST /api/auth/usuarios`, envie `{ "username": "ana", "senha": "senha-da-ana-123", "colaboradorId": 1 }`, usando o `id` da pessoa (veja em `GET /api/colaboradores`).
4. Saia, escolha **Funcionário** e entre com o login criado.

## Exemplos de uso da API

Todas as rotas, menos o login, exigem o cabeçalho `Authorization: Bearer <token>`.

**Login:** `POST /api/auth/login`
```json
{ "username": "admin", "senha": "uma-senha-longa-123" }
```

**Cadastrar colaborador** (empresa): `POST /api/colaboradores`
```json
{ "nome": "Ana Souza", "matricula": "A001", "cpf": "12345678901", "email": "ana@empresa.com", "cargo": "Analista", "departamento": "TI", "jornadaId": 1 }
```

**Bater ponto** (funcionário, sempre no horário atual): `POST /api/registros`
```json
{ "colaboradorId": 1, "tipo": "ENTRADA" }
```

**Lançar batida** (empresa, vira ajuste manual): `POST /api/registros`
```json
{ "colaboradorId": 1, "tipo": "ENTRADA", "dataHora": "2026-12-08T09:30:00", "justificativa": "Esqueceu de bater o ponto" }
```

**Conversar com a assistente:** `POST /api/chat`
```json
{ "conversationId": "conversa-1", "mensagem": "Quais irregularidades estão abertas?" }
```
Repita o mesmo `conversationId` para continuar a conversa. A assistente sabe quem está logado e aceita o nome ou a matrícula da pessoa.

**Erro de regra** (HTTP 422):
```json
{ "status": 422, "mensagem": "Sequência de batidas inválida: esperado [SAIDA_INTERVALO], recebido ENTRADA.", "detalhes": [], "timestamp": "..." }
```

## Fluxo de trabalho da equipe

1. `git checkout master` e depois `git pull`.
2. `git checkout -b feature/nome-da-tarefa`
3. Faça commits pequenos: `feat: ...`, `fix: ...`, `test: ...`, `docs: ...`
4. Rode os testes antes de enviar.
5. `git push -u origin feature/nome-da-tarefa` e abra um Pull Request para a `master`.
6. Outra integrante revisa e aprova. Depois, o PR é mesclado.

## Segurança

- Chaves e senhas ficam **somente** em variáveis de ambiente. O arquivo `.env` está no `.gitignore`; use o `.env.example` como modelo.
- Se uma chave for enviada ao GitHub por engano, **revogue-a no console do Groq imediatamente**.
- A assistente só consulta dados: não bate ponto, não altera registros e não mostra CPF nem e-mail.
