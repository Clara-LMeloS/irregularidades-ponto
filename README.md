
# Detecção de Irregularidades em Registro de Ponto

**Equipe 10 — #ElasTech | PagBank + SoulCode Academy**

Sistema inteligente de gestão de registro de ponto, desenvolvido para identificar possíveis irregularidades nas jornadas de trabalho, automatizar análises e auxiliar gestores e colaboradores na consulta de informações.

O projeto combina desenvolvimento full stack, segurança, regras de negócio baseadas na CLT, Machine Learning e inteligência artificial generativa, oferecendo uma solução integrada para a gestão de jornadas de trabalho.

---

## Sobre o projeto

Erros e possíveis fraudes nos registros de ponto, como atrasos mascarados por ajustes manuais, intervalos insuficientes, horas extras acima do limite e descanso inadequado entre jornadas, costumam ser identificados apenas no fechamento da folha de pagamento.

A conferência manual desses registros demanda tempo e pode estar sujeita a erros.

Nossa solução busca automatizar esse processo por meio de:

- Registro e gerenciamento de ponto.
- Cadastro de colaboradores e jornadas.
- Validação de regras de negócio baseadas na CLT.
- Identificação automatizada de irregularidades.
- Machine Learning para classificação de jornadas suspeitas.
- Inteligência artificial generativa para consulta de informações.
- Autenticação e autorização por perfil de acesso.
- Painéis específicos para empresas e funcionários.

As irregularidades identificadas são registradas como ocorrências para análise do RH.

Uma ocorrência representa um indício de irregularidade, e não uma acusação ou comprovação de fraude. A decisão final permanece sob responsabilidade humana.

---

## Integrantes

| Integrante | Responsabilidades |
|---|---|
| [Clara](https://github.com/Clara-LMeloS) | Base do projeto, infraestrutura, tratamento de erros, regras RN06 a RN09 e vídeo |
| [Júlia](https://github.com/juliamenger) | Colaborador e Jornada (CRUD) |
| [Isabela](https://github.com/isabela-molas) | Registro de ponto e regras de negócio |
| [Ana](https://github.com/anaeuz) | Assistente virtual, Spring AI, Groq e integração do front-end com a API |
| [Sofia](https://github.com/sofiabrsd-debug) | Machine Learning, geração de dados, treinamento e avaliação do modelo |
| [Mary](https://github.com/Maryzix) | Documentação, slides, front-end e segurança com JWT |

---

## Tecnologias utilizadas

### Back-end

- Java 21
- Spring Boot 3.5
- Spring Data JPA
- Spring Security
- Spring AI 1.1
- Bean Validation
- JWT — JSON Web Token
- Maven

### Front-end

- HTML5
- CSS3
- JavaScript
- Integração com API REST
- Interface adaptável a diferentes dispositivos

### Banco de dados

- H2 Database, em arquivo (padrão para rodar localmente)
- PostgreSQL (Docker e deploy)
- Hibernate

### Machine Learning

- Python 3.11
- pandas
- scikit-learn
- Random Forest
- joblib
- Jupyter Notebook
- FastAPI

### Inteligência artificial generativa

- Spring AI
- Groq
- Modelo openai/gpt-oss-120b
- ChatClient
- Memória conversacional
- Tool Calling

### Documentação e testes

- Swagger / OpenAPI
- JUnit 5
- Mockito
- Git
- GitHub

---

## Arquitetura do sistema

O projeto utiliza uma arquitetura em camadas, separando as responsabilidades da interface, segurança, regras de negócio, persistência de dados e inteligência artificial.

```mermaid
flowchart TD
    U[Empresa e Funcionário] --> F[Front-end HTML CSS JavaScript]
    F --> S[Spring Security - JWT]
    SW[Swagger] --> S
    S --> C[Controllers e DTOs]
    C --> B[Services e Regras de Negócio]
    B --> R[Repositories - JPA]
    R --> DB[(Banco H2)]
    B --> ML[API Python - FastAPI]
    ML --> RF[Random Forest]
    B --> AI[Spring AI - Javínia]
    AI --> G[Groq - GPT OSS 120B]
    AI --> T[Tool Calling]
    T --> R
```

### Estrutura de diretórios

```text
ponto-irregularidades/
├── backend/
│   └── src/main/java/br/com/equipe10/ponto/
│       ├── ai/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── exception/
│       ├── ml/
│       ├── model/
│       ├── repository/
│       ├── security/
│       └── service/
│
├── frontend/
│   ├── index.html
│   ├── assets/
│   ├── css/
│   └── js/
│
├── ml/
│   ├── notebooks/
│   │   └── treino_modelo.ipynb
│   ├── data/
│   │   └── jornadas_sinteticas.csv
│   ├── models/
│   │   ├── modelo_irregularidade.joblib
│   │   └── metadados.json
│   ├── api/
│   │   └── app.py
│   └── requirements.txt
│
└── scripts/
```

### Responsabilidades das camadas

| Camada | Responsabilidade |
|---|---|
| Controller | Disponibilização dos endpoints REST |
| DTO | Transferência e validação de dados |
| Service | Regras de negócio |
| Repository | Comunicação com o banco de dados |
| Model | Entidades e enums |
| Security | Autenticação, autorização e JWT |
| Exception | Tratamento centralizado de erros |
| AI | Assistente virtual Javínia |
| ML | Integração com o modelo preditivo |
| Config | Configurações gerais e dados iniciais |

---

## Funcionalidades

### Painel da empresa

- Visualização de indicadores.
- Cadastro de colaboradores.
- Consulta de colaboradores cadastrados.
- Gerenciamento de jornadas pela API.
- Consulta aos registros de ponto.
- Filtros por profissão.
- Visualização do cartão de ponto.
- Identificação de irregularidades.
- Registro de ajustes manuais com justificativa.
- Criação de usuários de funcionários pela API.
- Consulta e resolução de ocorrências pela API.
- Acesso à assistente virtual Javínia.

### Painel do funcionário

- Login individual.
- Registro de entrada.
- Registro de saída para intervalo.
- Registro de retorno do intervalo.
- Registro de saída.
- Consulta das próprias batidas.
- Consulta da jornada de trabalho.
- Acompanhamento do horário de expediente.
- Visualização das próprias ocorrências.
- Acesso à assistente virtual Javínia.

---

## Javínia — Assistente Virtual Inteligente

<p align="center">
  <img src="ponto-irregularidades/frontend/assets/javinia-chat.png" alt="Javínia" width="160">
</p>

A Javínia é a assistente virtual inteligente do sistema, desenvolvida para facilitar o acesso às informações relacionadas às jornadas de trabalho, registros de ponto e possíveis irregularidades.

A assistente utiliza Spring AI integrado à Groq, por meio do modelo de linguagem openai/gpt-oss-120b.

### Principais funcionalidades

- Conversação em linguagem natural.
- Perguntas sugeridas de acordo com o perfil de acesso.
- Campo para perguntas livres.
- Memória conversacional.
- Consulta aos registros de ponto.
- Consulta às jornadas de trabalho.
- Consulta às ocorrências identificadas pelo sistema.
- Orientações sobre horários e intervalos.
- Controle de acesso conforme o usuário autenticado.

### Como funciona

```mermaid
flowchart TD
    A[Usuário realiza uma pergunta] --> B[Interface da Javínia]
    B --> C[POST /api/chat]
    C --> D[Spring Security - JWT]
    D --> E[Spring AI]
    E <--> F[Groq]
    E <--> G[Tool Calling]
    G <--> H[(Banco de dados)]
    E --> I[Resposta em linguagem natural]
    I --> B
```

O front-end é responsável pela interface de conversação, enquanto o processamento das perguntas acontece no back-end.

As respostas às perguntas não são simuladas por condicionais ou palavras-chave em JavaScript. Todas as perguntas feitas à assistente por usuários autenticados são encaminhadas à API do Spring Boot.

As perguntas sugeridas funcionam como atalhos para facilitar a interação e também são encaminhadas ao Spring AI.

### Exemplos de perguntas — Empresa

- Quais são as irregularidades de hoje?
- Quais colaboradores apresentaram atrasos?
- Qual é o horário padrão da equipe?
- Como funciona o intervalo?
- Por que uma batida pode ser marcada como suspeita?
- Quais ocorrências estão abertas?

### Exemplos de perguntas — Funcionário

- Quais batidas eu fiz hoje?
- Fiz algo errado no meu ponto?
- Quanto tempo falta para o intervalo?
- Quanto tempo falta para eu sair?
- Quais horários são permitidos?

### Memória conversacional

O sistema utiliza um identificador de conversa, permitindo que a assistente mantenha o contexto das interações.

O identificador é enviado ao back-end por meio do campo conversationId.

### Segurança da assistente

A Javínia possui acesso somente para consulta.

A assistente não realiza batidas, não modifica registros, não cadastra colaboradores e não possui autorização para executar operações administrativas.

O acesso às informações respeita o perfil do usuário autenticado.

Para utilizar a Javínia, é necessário estar autenticado pelo back-end e possuir uma configuração válida da integração com a Groq.

---

## Machine Learning — Detecção de Irregularidades

O sistema utiliza um modelo de classificação Random Forest, desenvolvido em Python com a biblioteca scikit-learn.

O Random Forest combina múltiplas árvores de decisão para produzir uma classificação final, permitindo identificar padrões de comportamento relacionados às jornadas de trabalho.

### Base de dados

Como os registros reais de ponto contêm informações pessoais, foi desenvolvida uma base de dados sintética para o treinamento e a avaliação do modelo.

| Informação | Quantidade |
|---|---:|
| Jornadas sintéticas | 7.800 |
| Jornadas utilizadas na avaliação | 1.560 |
| Colaboradores inéditos no conjunto de teste | 24 |
| Variáveis de entrada | 9 |
| Limiar de classificação | 0,55 |

### Variáveis analisadas pelo modelo

| Variável | Descrição |
|---|---|
| dia_semana | Dia da semana |
| minutos_atraso | Quantidade de minutos de atraso |
| desvio_entrada_habitual | Diferença em relação ao horário habitual |
| duracao_intervalo_min | Duração do intervalo em minutos |
| horas_trabalhadas | Total de horas trabalhadas |
| horas_interjornada | Descanso entre jornadas |
| ajuste_manual | Existência de ajuste manual |
| segundos_zerados | Presença de segundos zerados no registro |
| origem | Origem do registro |

### Resultados da avaliação

| Métrica | Resultado |
|---|---:|
| Precisão | 93,2% |
| Recall | 79,8% |
| F1-Score | 86,0% |
| F2-Score | 82,1% |

### Matriz de confusão

| Classificação real | Previsto como normal | Previsto como irregular |
|---|---:|---:|
| Normal | 1.304 | 14 |
| Irregular | 49 | 193 |

O modelo apresentou:

- 1.304 verdadeiros negativos.
- 193 verdadeiros positivos.
- 14 falsos positivos.
- 49 falsos negativos.

### Comparação de desempenho

| Abordagem | Precisão | Recall | F1-Score |
|---|---:|---:|---:|
| Somente regras da CLT | 97% | 48% | 64% |
| Random Forest | 93,2% | 79,8% | 86% |

O modelo de Machine Learning apresentou maior capacidade de identificar casos irregulares em comparação com a abordagem baseada exclusivamente em regras, considerando a base sintética utilizada na avaliação.

### Integração com o back-end

Ao registrar a batida de SAIDA, o back-end reúne as informações da jornada e do histórico dos últimos 30 dias.

Essas informações são encaminhadas à API Python, que executa o modelo Random Forest e retorna a classificação e a probabilidade de irregularidade.

```mermaid
flowchart TD
    A[Registro de saída] --> B[Spring Boot]
    B --> C[Preparação das variáveis]
    C --> D[POST /predict - FastAPI]
    D --> E[Random Forest]
    E --> F[Score de risco]
    F --> G{Padrão suspeito?}
    G -->|Sim| H[Criação de ocorrência]
    G -->|Não| I[Registro sem ocorrência de ML]
    H --> J[(Banco de dados)]
    I --> J
```

O resultado é gravado no campo scoreRisco.

Caso seja identificado um padrão suspeito:

- A batida recebe o status SUSPEITO.
- É criada uma ocorrência PADRAO_SUSPEITO_ML.
- A ocorrência fica disponível para análise humana.

O sistema de registro de ponto continua funcionando caso a API de Machine Learning esteja indisponível. Nesse cenário, a análise preditiva e o score de risco não são gerados.

### Limitações do modelo

- O treinamento foi realizado com dados sintéticos.
- O modelo foi desenvolvido considerando jornadas de oito horas.
- A aplicação em outras cargas horárias pode exigir novo treinamento.
- O resultado não constitui prova de fraude.
- A utilização em ambientes reais exige validação adicional.

---

## Integração entre Machine Learning e Inteligência Artificial

O sistema utiliza duas abordagens complementares de inteligência artificial.

| Tecnologia | Responsabilidade |
|---|---|
| Random Forest | Classificar jornadas e identificar padrões suspeitos |
| Spring AI + Groq | Interpretar perguntas e gerar respostas em linguagem natural |
| FastAPI | Disponibilizar o modelo treinado |
| Tool Calling | Permitir consultas autorizadas aos dados do sistema |
| Spring Boot | Integrar os componentes e executar as regras de negócio |

O Machine Learning atua na análise preditiva das jornadas.

A Javínia atua como uma interface conversacional, permitindo consultar informações e ocorrências disponíveis no sistema, inclusive aquelas produzidas pelo modelo preditivo.

Dessa forma, o projeto combina inteligência artificial preditiva e inteligência artificial generativa, com responsabilidades distintas e complementares.

---

## Entidades

### Colaborador

Representa o funcionário cadastrado no sistema.

- Nome
- Matrícula
- CPF
- E-mail
- Cargo
- Departamento
- Status de atividade
- Jornada

### Jornada

Representa os horários e parâmetros da jornada de trabalho.

- Horário de entrada
- Horário de saída
- Carga horária diária
- Intervalo mínimo
- Tolerância de atraso

### RegistroPonto

Representa cada registro de ponto realizado.

- Colaborador
- Data e hora
- Tipo de batida
- Origem
- Status
- Justificativa, quando aplicável
- Score de risco

### Ocorrencia

Representa uma possível irregularidade identificada pelas regras de negócio ou pelo Machine Learning.

---

## Regras de negócio

| Código | Regra | Comportamento |
|---|---|---|
| RN01 | Matrícula e CPF devem ser únicos | Bloqueia |
| RN02 | Colaborador inativo não registra ponto | Bloqueia |
| RN03 | Batida não pode ser realizada no futuro | Bloqueia |
| RN04 | Sequência de batidas deve ser válida | Bloqueia |
| RN05 | Batida duplicada em menos de dois minutos | Bloqueia |
| RN06 | Intervalo inferior ao mínimo — CLT, art. 71 | Gera ocorrência |
| RN07 | Descanso inferior a 11 horas entre jornadas — CLT, art. 66 | Gera ocorrência |
| RN08 | Mais de duas horas extras no dia — CLT, art. 59 | Gera ocorrência |
| RN09 | Atraso acima da tolerância — CLT, art. 58, §1º | Gera ocorrência |
| RN10 | Ajuste manual exige justificativa | Bloqueia |

As regras representam os critérios adotados pelo projeto, considerando o escopo educacional da solução.

### Sequência de registro de ponto

```mermaid
flowchart LR
    A[ENTRADA] --> B[SAIDA_INTERVALO]
    B --> C[RETORNO_INTERVALO]
    C --> D[SAIDA]
```

---

## Perfis de acesso

O sistema utiliza autenticação baseada em JWT e controle de acesso por perfil.

### EMPRESA

Perfil administrativo responsável pela gestão do sistema.

Permissões:

- Cadastrar colaboradores e jornadas.
- Criar usuários de funcionários.
- Consultar todos os registros.
- Consultar todas as ocorrências.
- Realizar ajustes manuais com justificativa.
- Resolver ocorrências pela API.
- Utilizar a Javínia para consultas administrativas.

### FUNCIONARIO

Perfil individual do colaborador.

Permissões:

- Registrar o próprio ponto.
- Consultar os próprios registros.
- Consultar a própria jornada.
- Consultar as próprias ocorrências.
- Utilizar a Javínia para consultas relacionadas ao próprio ponto.

O cadastro de usuários é realizado exclusivamente pelo administrador. O sistema não possui cadastro público de funcionários.

---

## Como executar o projeto

### Pré-requisitos

- JDK 21.
- Python 3.11.
- Git.
- IntelliJ IDEA ou outro ambiente de desenvolvimento Java.
- Chave de API da Groq.

O projeto utiliza Maven Wrapper, portanto não é necessário instalar o Maven separadamente.

A chave da Groq pode ser obtida em:

https://console.groq.com/keys

---

### 1. Clonar o repositório

Clone este repositório utilizando a opção Code do GitHub.

Após a clonagem, abra a pasta do projeto no IntelliJ IDEA.

---

### 2. Configurar as variáveis de ambiente

| Variável | Finalidade |
|---|---|
| GROQ_API_KEY | Chave de acesso à inteligência artificial generativa |
| JWT_SECRET | Segredo utilizado para assinatura dos tokens JWT |
| ADMIN_USERNAME | Usuário administrador inicial |
| ADMIN_PASSWORD | Senha do administrador inicial |

O JWT_SECRET deve possuir pelo menos 32 bytes codificados em Base64.

A senha do administrador deve possuir entre 12 e 72 bytes.

Uma chave válida da Groq é necessária para o funcionamento da Javínia.

Nunca envie chaves, tokens ou senhas reais ao GitHub.

#### Configuração pelo IntelliJ

Acesse:

Run > Edit Configurations > Environment variables

Configure as variáveis:

```text
GROQ_API_KEY=sua_chave
JWT_SECRET=seu_segredo_base64
ADMIN_USERNAME=admin
ADMIN_PASSWORD=uma-senha-longa-123
```

#### Configuração pelo Windows — PowerShell

```powershell
$bytes = New-Object byte[] 32

$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

$rng.GetBytes($bytes)

$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

$rng.Dispose()

$env:GROQ_API_KEY = "sua_chave"

$env:ADMIN_USERNAME = "admin"

$env:ADMIN_PASSWORD = "uma-senha-longa-123"
```

#### Configuração pelo Linux ou macOS

```bash
read -rs GROQ_API_KEY

export GROQ_API_KEY

export JWT_SECRET=$(openssl rand -base64 32)

export ADMIN_USERNAME=admin

export ADMIN_PASSWORD=uma-senha-longa-123
```

Os valores acima são exemplos para desenvolvimento local.

As variáveis configuradas pelo terminal permanecem disponíveis apenas na sessão atual.

O administrador é criado na primeira inicialização com o banco vazio. Alterar a variável ADMIN_PASSWORD posteriormente não modifica automaticamente a senha já armazenada.

---

### 3. Executar o back-end

Acesse a pasta:

```bash
cd ponto-irregularidades/backend
```

#### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

#### Linux ou macOS

```bash
bash mvnw spring-boot:run
```

Também é possível executar a classe PontoApplication diretamente pelo IntelliJ, desde que as variáveis de ambiente estejam configuradas.

O back-end estará disponível em:

http://localhost:8080

---

### 4. Executar o Machine Learning

Abra um novo terminal na raiz do repositório.

```bash
cd ponto-irregularidades/ml
```

Crie o ambiente virtual:

```bash
python -m venv .venv
```

#### Windows

```powershell
.venv\Scripts\Activate.ps1
```

#### Linux ou macOS

```bash
source .venv/bin/activate
```

Instale as dependências:

```bash
pip install -r requirements.txt
```

Execute a API:

```bash
uvicorn api.app:app --host 127.0.0.1 --port 8000
```

A documentação da API estará disponível em:

http://localhost:8000/docs

O modelo treinado já está disponível no projeto:

```text
ml/models/modelo_irregularidade.joblib
```

Não é necessário realizar um novo treinamento para executar o sistema.

### Treinar novamente o modelo

```bash
jupyter notebook notebooks/treino_modelo.ipynb
```

Execute todas as células do notebook para realizar novamente as etapas de geração dos dados, treinamento e avaliação.

---

### 5. Executar o front-end

Abra um terceiro terminal na raiz do repositório.

```bash
cd ponto-irregularidades/frontend
```

Execute:

```bash
python -m http.server 5500
```

Acesse:

http://localhost:5500

O front-end foi desenvolvido utilizando HTML, CSS e JavaScript, sem a necessidade de instalar Node.js ou frameworks adicionais.

Recomenda-se utilizar um servidor HTTP local, em vez de abrir diretamente o arquivo index.html.

### Modo de demonstração

O código do front-end possui dados sintéticos e credenciais de demonstração para visualização da interface.

| Perfil | E-mail | Senha |
|---|---|---|
| Empresa | demo@ponto.com | ponto1234 |
| Funcionário | funcionario@ponto.com | ponto1234 |

Essas credenciais pertencem exclusivamente à simulação local e não substituem a autenticação real do back-end.

O fallback de autenticação para o modo de demonstração possui uma limitação conhecida e pode exigir ajuste adicional.

A Javínia não utiliza respostas simuladas em JavaScript. Sua utilização exige autenticação válida, back-end em execução e integração configurada com a Groq.

As credenciais simuladas não devem ser utilizadas como credenciais de produção.

### 6. Executar tudo com Docker (opcional)

Em vez dos passos 3, 4 e 5, é possível subir o back-end, o Machine Learning e o front-end com um único comando. É preciso ter o Docker instalado, com o Docker Compose.

Na pasta `ponto-irregularidades`, crie o arquivo `.env` a partir do modelo e preencha as cinco variáveis (`GROQ_API_KEY`, `JWT_SECRET`, `ADMIN_USERNAME`, `ADMIN_PASSWORD` e `DB_PASSWORD`):

```bash
cp .env.example .env       # Linux ou Mac
copy .env.example .env     # Windows
```

O `JWT_SECRET` precisa ser Base64 com pelo menos 32 bytes. No Linux ou Mac, gere com `openssl rand -base64 32`.

Depois, execute:

```bash
docker compose up --build
```

A primeira execução demora alguns minutos, porque baixa as imagens e as dependências. Quando terminar:

| Serviço | Endereço |
|---|---|
| Front-end | http://localhost:5500 |
| Swagger | http://localhost:8080/swagger-ui.html |
| API de Machine Learning | http://localhost:8000/docs |

No Docker, o banco é um PostgreSQL, que sobe num container próprio antes do back-end.

Para parar, use **Ctrl + C** ou `docker compose down`. O banco fica guardado no volume `postgres-dados` e continua existindo entre as execuções. Para começar do zero, use `docker compose down -v`.

O arquivo `.env` está no `.gitignore` e nunca deve ser enviado ao GitHub.

---

## Banco de dados

Por padrão, o projeto utiliza H2 Database com persistência local em arquivo. No Docker e no deploy, usa PostgreSQL (veja [Usar PostgreSQL](#usar-postgresql)).

O banco é criado automaticamente na primeira execução do sistema.

```text
jdbc:h2:file:./data/ponto
```

### Configurações locais

| Campo | Valor |
|---|---|
| JDBC URL | jdbc:h2:file:./data/ponto |
| Usuário | sa |
| Senha | Vazia |
| Driver | org.h2.Driver |

O console está configurado no endereço:

http://localhost:8080/h2-console

O acesso ao console também depende das configurações de segurança do back-end.

### Dados iniciais

Na primeira inicialização com o banco vazio, o sistema cria:

- Uma jornada padrão das 08h às 17h.
- Duas colaboradoras de exemplo.
- Um usuário administrador.

As matrículas iniciais são 0812 e 0712.

### Reiniciar o banco local

Para iniciar novamente com um banco vazio:

1. Pare o back-end.
2. Localize a pasta data criada na execução.
3. Realize um backup, caso necessário.
4. Exclua a pasta data.
5. Execute novamente o back-end.

A exclusão dessa pasta remove os dados armazenados anteriormente, incluindo usuários, colaboradores, registros e ocorrências.

No Docker, use `docker compose down -v` para apagar o banco.

### Usar PostgreSQL

O back-end troca o H2 pelo PostgreSQL quando estas variáveis de ambiente estão definidas:

| Variável | Exemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ponto` |
| `DB_USERNAME` | `ponto` |
| `DB_PASSWORD` | senha do banco |

As tabelas são criadas automaticamente na primeira execução, e os dados iniciais também.

No Render, o painel do banco mostra o host, a porta, o nome do banco, o usuário e a senha. A `DB_URL` precisa começar com `jdbc:postgresql://`, seguida de `host:porta/nome_do_banco`, com o usuário e a senha nas outras duas variáveis. A URL no formato `postgresql://usuario:senha@host/banco`, que o Render também mostra, não funciona diretamente no Java.

---

## Documentação da API — Swagger

A documentação interativa da API Spring Boot está disponível em:

http://localhost:8080/swagger-ui.html

O Swagger permite visualizar os endpoints, consultar os modelos de dados e executar requisições autenticadas.

### Autenticação no Swagger

1. Acesse POST /api/auth/login.
2. Informe o usuário e a senha.
3. Execute a requisição.
4. Copie o token JWT retornado.
5. Clique em Authorize.
6. Informe o token.
7. Execute os endpoints permitidos pelo seu perfil.

---

## Primeiro acesso ao sistema

### Acesso da empresa

1. Execute o back-end.
2. Execute o front-end.
3. Selecione o perfil Empresa.
4. Informe ADMIN_USERNAME e ADMIN_PASSWORD.
5. Acesse o painel administrativo.
6. Cadastre um colaborador ou utilize os dados iniciais.

### Criar o acesso de um funcionário

Após cadastrar um colaborador, acesse o Swagger e autentique-se como administrador.

Localize:

```text
POST /api/auth/usuarios
```

Exemplo:

```json
{
  "username": "ana",
  "senha": "senha-da-ana-123",
  "colaboradorId": 1
}
```

O colaboradorId deve corresponder ao identificador real do colaborador cadastrado.

Para consultar os colaboradores:

```text
GET /api/colaboradores
```

Após criar o usuário:

1. Saia da conta administrativa.
2. Selecione o perfil Funcionário.
3. Informe as credenciais criadas.
4. Acesse o painel individual.

O cadastro de um colaborador e a criação de suas credenciais de acesso são operações distintas.

---

## Exemplos de utilização da API

Os endpoints protegidos exigem autenticação JWT.

```http
Authorization: Bearer <token>
```

### Login

```http
POST /api/auth/login
```

```json
{
  "username": "admin",
  "senha": "uma-senha-longa-123"
}
```

### Criar usuário de funcionário

```http
POST /api/auth/usuarios
```

```json
{
  "username": "ana",
  "senha": "senha-da-ana-123",
  "colaboradorId": 1
}
```

### Cadastrar colaborador

```http
POST /api/colaboradores
```

```json
{
  "nome": "Ana Souza",
  "matricula": "A001",
  "cpf": "12345678901",
  "email": "ana@empresa.com",
  "cargo": "Analista",
  "departamento": "TI",
  "jornadaId": 1
}
```

Os dados acima são ilustrativos e devem ser substituídos por dados de teste válidos.

### Consultar colaboradores

```http
GET /api/colaboradores
```

### Consultar jornadas

```http
GET /api/jornadas
```

### Registrar ponto

```http
POST /api/registros
```

```json
{
  "colaboradorId": 1,
  "tipo": "ENTRADA"
}
```

O funcionário registra o próprio ponto utilizando o horário atual do servidor.

### Registrar ajuste manual

```http
POST /api/registros
```

```json
{
  "colaboradorId": 1,
  "tipo": "ENTRADA",
  "dataHora": "2026-12-08T09:30:00",
  "justificativa": "Esqueceu de bater o ponto"
}
```

Essa operação é destinada ao perfil Empresa.

### Consultar registros

```http
GET /api/registros
```

### Consultar ocorrências

```http
GET /api/ocorrencias
```

### Consultar informações do funcionário autenticado

```http
GET /api/eu
```

### Conversar com a Javínia

```http
POST /api/chat
```

```json
{
  "conversationId": null,
  "mensagem": "Quais irregularidades estão abertas?"
}
```

Na primeira interação, o identificador da conversa pode ser recebido do back-end.

Para manter o contexto, reutilize o conversationId retornado nas próximas requisições.

### Exemplo de erro de regra de negócio

HTTP 422:

```json
{
  "status": 422,
  "mensagem": "Sequência de batidas inválida: esperado [SAIDA_INTERVALO], recebido ENTRADA.",
  "detalhes": [],
  "timestamp": "..."
}
```

---

## API de Machine Learning

A API do modelo utiliza FastAPI e disponibiliza o endpoint:

```http
POST /predict
```

### Exemplo de requisição

```json
{
  "dia_semana": 2,
  "minutos_atraso": 60,
  "desvio_entrada_habitual": 60,
  "duracao_intervalo_min": 65,
  "horas_trabalhadas": 8.1,
  "horas_interjornada": 15,
  "ajuste_manual": 1,
  "segundos_zerados": 0,
  "origem": "APP"
}
```

O modelo realiza a classificação utilizando as variáveis recebidas e retorna informações relacionadas à probabilidade de irregularidade.

A documentação completa do modelo está disponível em:

[Documentação do Machine Learning](ponto-irregularidades/ml/README.md)

---

## Segurança

O sistema implementa mecanismos de segurança para autenticação, autorização e proteção dos dados.

### Recursos implementados

- Spring Security.
- Autenticação JWT.
- Controle de acesso por perfil.
- Proteção dos endpoints administrativos.
- Validação de dados de entrada.
- Tratamento centralizado de exceções.
- Controle de acesso às informações da assistente virtual.
- Separação entre as permissões de empresa e funcionário.

### Boas práticas

- Não armazenar chaves de API diretamente no código.
- Não versionar arquivos contendo credenciais.
- Utilizar variáveis de ambiente.
- Utilizar o arquivo .env.example como referência.
- Não compartilhar tokens JWT.
- Não versionar o banco de dados local.
- Utilizar senhas seguras.
- Revogar imediatamente credenciais expostas.
- Desabilitar o console H2 em ambientes públicos.
- Utilizar HTTPS em produção.
- Desativar o modo de demonstração em produção.

A Javínia é destinada à consulta de informações e não possui ferramentas de alteração de registros de ponto.

---

## Privacidade e responsabilidade

O projeto considera princípios de privacidade e proteção de dados.

A base utilizada no treinamento do Machine Learning é sintética, evitando a utilização de dados pessoais reais nessa etapa.

As classificações produzidas pelo modelo representam indícios de irregularidade e devem ser submetidas à revisão humana.

O sistema não tem como objetivo substituir decisões do RH, mas fornecer informações que auxiliem na análise e na tomada de decisões.

Para utilização em ambientes reais, são necessárias validações adicionais de segurança, privacidade, desempenho e adequação à legislação aplicável.

---

## Testes automatizados

O back-end utiliza JUnit 5 e Mockito para validar regras de negócio e funcionalidades.

### Executar os testes

Acesse:

```bash
cd ponto-irregularidades/backend
```

#### Windows

```powershell
.\mvnw.cmd test
```

#### Linux ou macOS

```bash
bash mvnw test
```

A documentação original registra uma suíte de 79 testes, incluindo dois testes desabilitados que representam limitações conhecidas.

### Áreas de validação

- Cadastro de colaboradores.
- Jornadas de trabalho.
- Registro de ponto.
- Regras de negócio.
- Tratamento de irregularidades.
- Autenticação e autorização.
- Tratamento de exceções.

---

## Interface e experiência do usuário

O front-end foi desenvolvido com foco em usabilidade, clareza visual e facilidade de navegação.

A interface apresenta:

- Tela de login.
- Separação entre empresa e funcionário.
- Painel administrativo.
- Painel individual de registro de ponto.
- Indicadores e ocorrências.
- Tabelas de colaboradores.
- Filtros de registros.
- Visualização do cartão de ponto.
- Assistente virtual integrada.

O projeto contempla a evolução da interface para diferentes tamanhos de tela, com melhorias de responsividade, navegação mobile e personalização visual.

---

## Deploy e hospedagem

O sistema está preparado para ser publicado no Render, em quatro serviços:

| Componente | Tipo no Render | Pasta (Root Directory) |
|---|---|---|
| Banco de dados | Postgres | — |
| Machine Learning | Web Service (Docker) | `ponto-irregularidades/ml` |
| Back-end Spring Boot | Web Service (Docker) | `ponto-irregularidades/backend` |
| Front-end | Static Site | `ponto-irregularidades/frontend` |

Crie todos na **mesma região** e com o repositório do GitHub conectado. A cada push na branch escolhida, o Render publica de novo.

### 1. Banco de dados

1. No painel do Render, clique em **New > Postgres** e escolha o plano **Free**.
2. Quando o banco estiver pronto, anote o **Hostname** interno, a **Port**, o **Database**, o **Username** e o **Password**.

### 2. Machine Learning

1. **New > Web Service**, escolha o repositório e, em **Language**, selecione **Docker**.
2. **Root Directory:** `ponto-irregularidades/ml`. Plano **Free**.
3. Depois de publicado, anote o endereço (ex.: `https://ponto-ml.onrender.com`) e confira em `/docs`.

### 3. Back-end

1. **New > Web Service**, **Docker**, **Root Directory:** `ponto-irregularidades/backend`. Plano **Free**.
2. Em **Environment**, cadastre:

| Variável | Valor |
|---|---|
| `GROQ_API_KEY` | chave do Groq |
| `JWT_SECRET` | Base64 com pelo menos 32 bytes (`openssl rand -base64 32`) |
| `ADMIN_USERNAME` | usuário do admin |
| `ADMIN_PASSWORD` | senha do admin (12 a 72 caracteres) |
| `DB_URL` | `jdbc:postgresql://HOSTNAME:PORT/DATABASE`, com os dados do passo 1 |
| `DB_USERNAME` | Username do passo 1 |
| `DB_PASSWORD` | Password do passo 1 |
| `ML_API_URL` | endereço do passo 2 |
| `JAVA_TOOL_OPTIONS` | `-Duser.timezone=America/Sao_Paulo -XX:MaxRAMPercentage=75` |

3. Depois de publicado, confira em `https://SEU-BACKEND.onrender.com/swagger-ui.html`.

A porta é informada pelo Render na variável `PORT`, e o back-end e o ML já a utilizam.

### 4. Front-end

1. **New > Static Site**, **Root Directory:** `ponto-irregularidades/frontend`.
2. **Build Command:**
   ```bash
   echo "window.PONTO_API_URL = '$API_URL';" > js/config.js
   ```
3. **Publish Directory:** `.`
4. Em **Environment**, cadastre `API_URL` com o endereço do back-end seguido de `/api` (ex.: `https://ponto-backend.onrender.com/api`).

O arquivo `js/config.js` guarda o endereço da API. No repositório, ele aponta para `localhost`; no Render, o comando de build o recria com o endereço público.

### 5. Liberar o front no back-end

No back-end, acrescente a variável `CORS_ORIGINS` com o endereço do front (ex.: `https://ponto-front.onrender.com`) e salve. O Render publica o back-end de novo. Para liberar mais de um endereço, separe-os por vírgula.

### Limitações do plano gratuito

- Os serviços web gratuitos desligam depois de 15 minutos sem acesso e levam até um minuto para voltar. Antes de uma demonstração, abra o front e o Swagger alguns minutos antes.
- O banco Postgres gratuito expira 30 dias depois de criado.
- A memória das instâncias gratuitas é pequena. Se o back-end reiniciar por falta de memória, reduza o `MaxRAMPercentage` ou use um plano pago.

Chaves e senhas ficam **somente** nas variáveis do Render, nunca no código.

---

## Fluxo de trabalho da equipe

O desenvolvimento do projeto utiliza Git e GitHub para controle de versão e colaboração entre as integrantes.

### Atualizar a branch principal

```bash
git checkout master
git pull
```

### Criar uma branch

```bash
git checkout -b feature/nome-da-tarefa
```

### Realizar um commit

```bash
git add .
git commit -m "feat: descrição da funcionalidade"
```

### Enviar as alterações

```bash
git push -u origin feature/nome-da-tarefa
```

Após o envio, deve ser aberto um Pull Request para a branch master.

As alterações são revisadas por outra integrante antes da integração à branch principal.

### Convenção de commits

| Prefixo | Finalidade |
|---|---|
| feat | Nova funcionalidade |
| fix | Correção de erro |
| docs | Alteração na documentação |
| refactor | Refatoração do código |
| test | Criação ou alteração de testes |
| style | Ajustes de estilo e formatação |
| chore | Configurações e manutenção |

---

## Limitações e melhorias futuras

- Validação do modelo com dados reais devidamente anonimizados.
- Ampliação do modelo para diferentes tipos de jornada.
- Melhorias contínuas na experiência mobile.
- Alternância entre modo claro e modo escuro.
- Evolução do gerenciamento de usuários.
- Recuperação de senha.
- Integração com provedores externos de autenticação.
- Migração do banco local para um banco de produção.
- Publicação do sistema no Render.
- Monitoramento e acompanhamento dos serviços.
- Ampliação da cobertura de testes automatizados.
- Evolução das funcionalidades da Javínia.

---

## Diferenciais do projeto

- Integração entre Java e Python.
- Aplicação prática de Machine Learning.
- Inteligência artificial generativa integrada ao sistema.
- Assistente virtual com memória conversacional.
- Detecção de irregularidades baseada em regras e classificação preditiva.
- Separação de responsabilidades por camadas.
- Autenticação e autorização com JWT.
- Documentação interativa da API.
- Utilização de dados sintéticos.
- Desenvolvimento colaborativo entre mulheres na tecnologia.

---

## Agradecimentos

Este projeto foi desenvolvido durante o programa #ElasTech, uma iniciativa do PagBank em parceria com a SoulCode Academy, voltada à formação e ao desenvolvimento de mulheres na área de tecnologia.

Agradecemos ao PagBank e à SoulCode Academy pela oportunidade de aprendizado, desenvolvimento profissional e crescimento.

Agradecemos especialmente à professora Flora, por compartilhar seus conhecimentos, orientar nossa evolução e incentivar nosso desenvolvimento ao longo dessa jornada.

Agradecemos também a todas as integrantes da Equipe 10, pela dedicação, colaboração, troca de conhecimentos e compromisso durante o desenvolvimento deste projeto.

Mais do que uma solução tecnológica, este projeto representa uma jornada de aprendizado, trabalho em equipe, superação de desafios e desenvolvimento profissional.

---

<p align="center">
  <strong>Desenvolvido com dedicação pela Equipe 10 — #ElasTech</strong>
</p>

<p align="center">
  PagBank + SoulCode Academy | 2026
</p>

<p align="center">
  Mulheres construindo o futuro da tecnologia.
</p>
