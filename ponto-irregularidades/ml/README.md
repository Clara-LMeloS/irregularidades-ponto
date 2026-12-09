# Machine learning: detecção de irregularidades

Classificador (**Random Forest**) que recebe o resumo de uma jornada diária e devolve a probabilidade de haver indícios de irregularidade.

## Resultados (teste com 24 colaboradores que o modelo nunca viu)

| | Precisão | Recall | F1 |
|---|---|---|---|
| Só regras da CLT | 0,97 | 0,48 | 0,64 |
| **Random Forest** | **0,93** | **0,80** | **0,86** |

As regras não detectam batida por terceiros nem atraso mascarado; o modelo detecta.

**Limitação:** os dados são sintéticos (dados reais de ponto são pessoais, LGPD). O resultado é um indício para revisão humana, não uma prova.

## Arquivos

- `notebooks/treino_modelo.ipynb`: geração dos dados, análise, treino e avaliação
- `data/jornadas_sinteticas.csv`: 7.800 jornadas simuladas
- `models/modelo_irregularidade.joblib`: modelo treinado
- `models/metadados.json`: limiar de decisão e métricas
- `api/app.py`: API que serve o modelo

## Como rodar (Windows, PowerShell)

```powershell
cd ml
python -m venv .venv
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
jupyter notebook notebooks/treino_modelo.ipynb   # treinar (Run > Run All Cells)
uvicorn api.app:app --port 8000                  # API: http://localhost:8000/docs
```

Exemplo para `POST /predict` (atraso mascarado):

```json
{
  "dia_semana": 2, "minutos_atraso": 60, "desvio_entrada_habitual": 60,
  "duracao_intervalo_min": 65, "horas_trabalhadas": 8.1, "horas_interjornada": 15,
  "ajuste_manual": 1, "segundos_zerados": 0, "origem": "APP"
}
```
Troque `ajuste_manual` para `0` e o resultado passa a ser normal.

## Integração com o backend Java

Ao bater a **SAIDA**, o backend monta os 9 campos a partir das batidas do dia e dos últimos 30 dias e chama `POST /predict`. O código fica no pacote `br.com.equipe10.ponto.ml`.

- O resultado é gravado em `scoreRisco` da batida.
- Se for irregular, a batida vira `SUSPEITO` e é criada uma ocorrência `PADRAO_SUSPEITO_ML`.
- Se a API de ML estiver desligada, o ponto é registrado normalmente, sem score.
- O endereço da API fica em `ml.api.url`, no `application.yml`.

O modelo foi treinado com jornadas de 8h. Para outras cargas horárias, seria preciso retreinar.
