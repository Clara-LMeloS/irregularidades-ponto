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
