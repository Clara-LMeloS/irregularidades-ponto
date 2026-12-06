# Equipe 10 - Deteccao de irregularidades em registro de ponto

## 1. Sobre o projeto
[Mary: explicar o tema em 3 a 5 linhas]

## 2. Equipe
| Integrante | Nome |
|---|---|
| 1 | Clara |
| 2 | Julia |
| 3 | Isabela |
| 4 | Ana |
| 5 | Sofia |
| 6 | Mary |

## 3. Tecnologias
- Java 21 + Spring Boot (API em camadas)
- JPA + PostgreSQL
- Spring AI + Groq (assistente virtual)
- Python + scikit-learn (machine learning)

## 4. Regras de negocio
| Codigo | Regra | Tipo (bloqueia / sinaliza) |
|---|---|---|
| RN01 | [preencher] | |
| RN02 | [preencher] | |
| RN03 | [preencher] | |
| RN04 | [preencher] | |
| RN05 | [preencher] | |

## 5. Como rodar
1. Subir o banco: `docker compose up -d`
2. Definir a variavel de ambiente `GROQ_API_KEY` (nunca no codigo)
3. Abrir `backend/` no IntelliJ e rodar `PontoApplication`
4. Swagger: http://localhost:8080/swagger-ui.html
5. Machine learning: ver `ml/` ([Sofia: passos])

## 6. Diagramas
Ver pasta `docs/diagramas/`.
