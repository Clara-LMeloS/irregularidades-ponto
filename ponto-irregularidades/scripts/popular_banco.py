"""Popula o banco com funcionários, logins e batidas dos últimos dias úteis, usando a API.

Tudo passa pelas regras do sistema, então as ocorrências (atraso, intervalo curto,
hora extra, descanso curto entre jornadas) são geradas de verdade.

Uso, com o backend rodando:
    python scripts/popular_banco.py              # 10 dias úteis
    python scripts/popular_banco.py --dias 20

Usuário e senha do admin vêm de ADMIN_USERNAME e ADMIN_PASSWORD; se não existirem, o script pergunta.
Pode rodar de novo sem duplicar: quem já existe e os dias que já têm batidas são pulados.

Atenção: batidas lançadas pela empresa entram como AJUSTE_MANUAL, que é um dos sinais do modelo de ML.
Com a API de ML ligada, muitos dias podem ser marcados como suspeitos.
"""
import argparse
import datetime as dt
import getpass
import json
import os
import random
import sys
import urllib.error
import urllib.request

JUSTIFICATIVA = "Carga de dados de demonstração"
SENHA_FUNCIONARIOS = "senha-teste-123"

JORNADAS = [
    # descrição, entrada, saída, carga diária (min), intervalo mínimo (min), tolerância (min), início do almoço
    ("Comercial", "08:00", "17:00", 480, 60, 5, "12:00"),
    ("Turno da manhã", "07:00", "16:00", 480, 60, 10, "11:00"),
]

# nome, matrícula, cargo, departamento, jornada, perfil de comportamento
PESSOAS = [
    ("Beatriz Lima", "B101", "Analista de RH", "RH", "Comercial", "pontual"),
    ("Carlos Mendes", "B102", "Desenvolvedor", "TI", "Comercial", "atrasa"),
    ("Daniela Rocha", "B103", "Designer", "Produto", "Comercial", "intervalo_curto"),
    ("Eduardo Alves", "B104", "Desenvolvedor", "TI", "Comercial", "hora_extra"),
    ("Fernanda Costa", "B105", "Suporte", "Atendimento", "Turno da manhã", "pontual"),
    ("Gabriel Souza", "B106", "Suporte", "Atendimento", "Turno da manhã", "descanso_curto"),
    ("Helena Martins", "B107", "Analista de RH", "RH", "Turno da manhã", "pontual"),
    ("Igor Pereira", "B108", "Designer", "Produto", "Comercial", "misto"),
]

SEM_ACENTO = str.maketrans("áàâãéêíóôõúç", "aaaaeeiooouc")


class Api:
    def __init__(self, url):
        self.url = url.rstrip("/") + "/api"
        self.token = None

    def chamar(self, caminho, corpo=None):
        dados = None if corpo is None else json.dumps(corpo).encode()
        pedido = urllib.request.Request(self.url + caminho, data=dados, method="GET" if corpo is None else "POST")
        pedido.add_header("Content-Type", "application/json")
        if self.token:
            pedido.add_header("Authorization", "Bearer " + self.token)
        try:
            with urllib.request.urlopen(pedido, timeout=30) as r:
                texto = r.read().decode()
                return r.status, (json.loads(texto) if texto else None)
        except urllib.error.HTTPError as e:
            texto = e.read().decode()
            try:
                return e.code, json.loads(texto)
            except ValueError:
                return e.code, {"mensagem": texto}


def hora(texto, dia, mais_minutos=0, aleatorio=None):
    h, m = map(int, texto.split(":"))
    momento = dt.datetime.combine(dia, dt.time(h, m)) + dt.timedelta(minutes=mais_minutos)
    # segundos aleatórios: batidas reais quase nunca caem no segundo zero
    return momento.replace(second=aleatorio.randint(1, 59))


def dias_uteis(quantidade):
    dias, dia = [], dt.date.today()
    while len(dias) < quantidade:
        dia -= dt.timedelta(days=1)
        if dia.weekday() < 5:
            dias.append(dia)
    return sorted(dias)


def batidas_do_dia(perfil, jornada, dia, aleatorio, saida_anterior_tarde):
    """Devolve as 4 batidas do dia e se a saída foi muito tarde (para o perfil descanso_curto)."""
    _, entrada, saida, _, intervalo, tolerancia, almoco = jornada
    sorteio = aleatorio.random()
    atraso = perfil == "atrasa" and sorteio < 0.4 or perfil == "misto" and sorteio < 0.15
    intervalo_curto = perfil == "intervalo_curto" and sorteio < 0.4 or perfil == "misto" and 0.15 <= sorteio < 0.3
    hora_extra = perfil == "hora_extra" and sorteio < 0.4 or perfil == "misto" and 0.3 <= sorteio < 0.45
    sai_tarde = perfil == "descanso_curto" and not saida_anterior_tarde and sorteio < 0.35

    e = hora(entrada, dia, aleatorio.randint(tolerancia + 10, tolerancia + 45) if atraso
             else aleatorio.randint(-10, min(tolerancia, 4)), aleatorio)
    if saida_anterior_tarde:
        e = hora(entrada, dia, aleatorio.randint(-5, 0), aleatorio)
    si = hora(almoco, dia, aleatorio.randint(-5, 10), aleatorio)
    duracao = aleatorio.randint(25, intervalo - 15) if intervalo_curto else aleatorio.randint(intervalo + 1, intervalo + 10)
    ri = si + dt.timedelta(minutes=duracao, seconds=aleatorio.randint(0, 30))
    if hora_extra:
        s = hora(saida, dia, aleatorio.randint(150, 210), aleatorio)
    elif sai_tarde:
        s = hora("23:00", dia, aleatorio.randint(0, 20), aleatorio)
    else:
        s = hora(saida, dia, aleatorio.randint(-2, 15), aleatorio)
    return [("ENTRADA", e), ("SAIDA_INTERVALO", si), ("RETORNO_INTERVALO", ri), ("SAIDA", s)], sai_tarde


def main():
    parser = argparse.ArgumentParser(description="Popula o banco com dados de demonstração pela API.")
    parser.add_argument("--url", default="http://localhost:8080")
    parser.add_argument("--dias", type=int, default=10, help="quantos dias úteis antes de hoje (máximo 40)")
    parser.add_argument("--semente", type=int, default=10, help="mude para gerar outros horários")
    args = parser.parse_args()
    if not 1 <= args.dias <= 40:
        sys.exit("Use --dias entre 1 e 40.")
    aleatorio = random.Random(args.semente)
    api = Api(args.url)

    usuario = os.environ.get("ADMIN_USERNAME") or input("Usuário do admin: ")
    senha = os.environ.get("ADMIN_PASSWORD") or getpass.getpass("Senha do admin: ")
    try:
        status, r = api.chamar("/auth/login", {"username": usuario, "senha": senha})
    except urllib.error.URLError:
        sys.exit(f"Não consegui falar com {args.url}. O backend está rodando?")
    if status != 200:
        sys.exit("Usuário ou senha do admin incorretos.")
    api.token = r["token"]

    # jornadas
    _, existentes = api.chamar("/jornadas")
    jornada_id = {j["descricao"]: j["id"] for j in existentes}
    for j in JORNADAS:
        if j[0] not in jornada_id:
            status, r = api.chamar("/jornadas", {
                "descricao": j[0], "horaEntrada": j[1], "horaSaida": j[2],
                "cargaHorariaDiariaMin": j[3], "intervaloMinimoMin": j[4], "toleranciaMin": j[5]})
            if status != 201:
                sys.exit(f"Erro ao criar a jornada {j[0]}: {r.get('mensagem')}")
            jornada_id[j[0]] = r["id"]
    print(f"Jornadas: {', '.join(jornada_id)}")

    # colaboradores e logins
    _, existentes = api.chamar("/colaboradores")
    por_matricula = {c["matricula"]: c["id"] for c in existentes}
    novos = logins = 0
    for i, (nome, matricula, cargo, departamento, jornada, _) in enumerate(PESSOAS):
        if matricula not in por_matricula:
            email = nome.lower().translate(SEM_ACENTO).replace(" ", ".") + "@empresa.com"
            status, r = api.chamar("/colaboradores", {
                "nome": nome, "matricula": matricula, "cpf": f"9000000{i + 1:04d}", "email": email,
                "cargo": cargo, "departamento": departamento, "jornadaId": jornada_id[jornada]})
            if status != 201:
                print(f"  Não criei {nome}: {r.get('mensagem')}")
                continue
            por_matricula[matricula] = r["id"]
            novos += 1
        login = nome.split()[0].lower().translate(SEM_ACENTO)
        status, _ = api.chamar("/auth/usuarios", {
            "username": login, "senha": SENHA_FUNCIONARIOS, "colaboradorId": por_matricula[matricula]})
        logins += status == 201
    print(f"Colaboradores novos: {novos}. Logins novos: {logins} (senha de todos: {SENHA_FUNCIONARIOS}).")

    # batidas
    dias = dias_uteis(args.dias)
    _, ja_lancadas = api.chamar(f"/registros/periodo?de={dias[0]}&ate={dias[-1]}")
    dias_ocupados = {(b["colaboradorId"], b["dataHora"][:10]) for b in ja_lancadas or []}
    jornadas = {j[0]: j for j in JORNADAS}
    criadas, erros = 0, []
    for nome, matricula, _, _, jornada, perfil in PESSOAS:
        colaborador = por_matricula.get(matricula)
        if colaborador is None:
            continue
        saiu_tarde = False
        for dia in dias:
            batidas, sai_tarde = batidas_do_dia(perfil, jornadas[jornada], dia, aleatorio, saiu_tarde)
            saiu_tarde = sai_tarde
            if (colaborador, dia.isoformat()) in dias_ocupados:
                continue
            for tipo, momento in batidas:
                status, r = api.chamar("/registros", {
                    "colaboradorId": colaborador, "tipo": tipo,
                    "dataHora": momento.isoformat(), "justificativa": JUSTIFICATIVA})
                if status == 201:
                    criadas += 1
                else:
                    erros.append(f"{nome} {momento:%d/%m %H:%M} {tipo}: {r.get('mensagem')}")
                    break  # sem essa batida, as próximas do dia quebrariam a sequência
        print(f"  {nome}: ok")
    print(f"Batidas criadas: {criadas}.")
    if erros:
        print(f"Batidas recusadas: {len(erros)}. Primeiras:")
        for e in erros[:5]:
            print("  - " + e)

    _, ocorrencias = api.chamar("/ocorrencias")
    print(f"Ocorrências abertas agora: {len(ocorrencias or [])}.")


if __name__ == "__main__":
    main()
