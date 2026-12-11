FROM python:3.11-slim
WORKDIR /app
COPY requirements-api.txt .
RUN pip install --no-cache-dir -r requirements-api.txt
COPY api/ api/
COPY models/ models/
RUN useradd --system ml
USER ml
EXPOSE 8000
# O Render informa a porta pela variável PORT; localmente, usa 8000
CMD ["sh", "-c", "uvicorn api.app:app --host 0.0.0.0 --port ${PORT:-8000}"]
