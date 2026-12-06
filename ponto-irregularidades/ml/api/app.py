from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="API de ML - Registro de ponto")

# TODO (Sofia): carregar o modelo salvo em ../models/modelo_irregularidade.joblib


class Jornada(BaseModel):
    # TODO (Sofia): campos de entrada (as features do modelo)
    pass


@app.get("/health")
def health():
    return {"status": "ok"}


# TODO (Sofia): POST /predict -> devolve score_risco e irregular
