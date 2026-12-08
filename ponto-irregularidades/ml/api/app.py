"""
API que serve o modelo treinado para o backend Java.

Como rodar (dentro da pasta ml, com o ambiente virtual ativo):
    uvicorn api.app:app --port 8000 --reload
Documentação automática: http://localhost:8000/docs
"""
import json
from pathlib import Path
from typing import Literal

import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel, Field

PASTA_MODELOS = Path(__file__).resolve().parent.parent / "models"
modelo = joblib.load(PASTA_MODELOS / "modelo_irregularidade.joblib")
metadados = json.loads((PASTA_MODELOS / "metadados.json").read_text(encoding="utf-8"))
LIMIAR = metadados["limiar"]

app = FastAPI(title="ML - Irregularidades em Registro de Ponto")


class Jornada(BaseModel):
    dia_semana: int = Field(ge=0, le=6, description="0 = segunda ... 6 = domingo")
    minutos_atraso: float = Field(ge=0)
    desvio_entrada_habitual: float = Field(ge=0, description="minutos de diferença para o horário de costume")
    duracao_intervalo_min: float = Field(ge=0)
    horas_trabalhadas: float = Field(ge=0)
    horas_interjornada: float = Field(ge=0, description="horas de descanso desde a saída do dia anterior")
    ajuste_manual: int = Field(ge=0, le=1)
    segundos_zerados: int = Field(ge=0, le=1)
    origem: Literal["APP", "WEB", "RELOGIO", "AJUSTE_MANUAL"] = "APP"


@app.post("/predict")
def prever(jornada: Jornada):
    dados = jornada.model_dump()
    if dados["origem"] == "AJUSTE_MANUAL":  # no Java, ajuste manual é um tipo de origem
        dados["ajuste_manual"] = 1
    score = float(modelo.predict_proba(pd.DataFrame([dados])[metadados["features"]])[0][1])
    return {"score_risco": round(score, 4), "irregular": score >= LIMIAR, "limiar": LIMIAR}


@app.get("/health")
def saude():
    return {"status": "ok", "modelo": metadados["modelo"]}
