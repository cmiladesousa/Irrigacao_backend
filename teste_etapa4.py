#!/usr/bin/env python3
"""Teste de integracao local, sem hardware. Cria dados ficticios no H2."""
import json, os, subprocess, time, uuid, urllib.request, urllib.error
BASE = "http://localhost:8080/api"
USER = os.environ.get("MQTT_USERNAME", "admin")
PASSWORD = os.environ.get("MQTT_PASSWORD")
if not PASSWORD:
    raise SystemExit("Configure MQTT_PASSWORD antes de executar.")
SUFIXO = uuid.uuid4().hex[:12]
DISP = "ESP32_TESTE_" + SUFIXO
SESSAO = uuid.uuid4().hex[:16]

def api(method, path, data=None, expected=200):
    req = urllib.request.Request(BASE+path, data=None if data is None else json.dumps(data).encode(), method=method, headers={"Content-Type":"application/json"})
    try:
        with urllib.request.urlopen(req, timeout=10) as r:
            status, raw = r.status, r.read()
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read()
    assert status == expected, (method, path, status, raw.decode())
    return json.loads(raw) if raw else None

def pub(suffix, data):
    subprocess.run(["mosquitto_pub", "-h", "localhost", "-p", "1883", "-u", USER, "-P", PASSWORD, "-q", "1", "-t", f"irrigacao/{DISP}/{suffix}", "-m", json.dumps(data)], check=True, timeout=10)

def wait_for(fn, predicate):
    deadline = time.monotonic()+8
    while time.monotonic()<deadline:
        value=fn()
        if predicate(value): return value
        time.sleep(.25)
    raise AssertionError(f"Timeout: {value}")

u=api("POST","/usuarios",{"nome":"Usuario teste","email":f"teste-{SUFIXO}@example.com","senha":uuid.uuid4().hex},201)
assert "senhaHash" not in u and "senha" not in u
uid=u["id"]; path=f"/usuarios/{uid}/plantas"
api("POST",f"/usuarios/{uid}/dispositivos",{"identificador":DISP},201)
p1=api("POST",path,{"nome":"Planta A","nomeEspecie":"Especie de teste","umidadeMinima":30,"umidadeIdeal":50,"umidadeMaxima":80},201)
p2=api("POST",path,{"nome":"Planta B","nomeEspecie":"Especie de teste"},201)
a=path+f"/{p1['id']}"; b=path+f"/{p2['id']}"
api("PUT",a+f"/dispositivo/{DISP}")
api("PUT",b+f"/dispositivo/{DISP}",expected=409)
print("OK: cadastro, associacao e rejeicao de dispositivo duplicado")
pub("bomba/estado",{"dispositivoId":DISP,"sessao":SESSAO,"seq":0,"seqInicio":0,"ligada":False,"motivo":"CONECTADO","duracaoMs":0,"intervaloSegundos":5})
for umidade, bruto, estado in [(20,2840,"SOLO_SECO"),(45,2390,"SOLO_ADEQUADO"),(85,1670,"SOLO_MUITO_UMIDO")]:
    pub("umidade",{"dispositivoId":DISP,"umidade":umidade,"bruto":bruto})
    r=wait_for(lambda:api("GET",a+"/estado"),lambda x:x["umidade"]==umidade and x["online"] and not x["leituraDesatualizada"])
    assert r["estado"]==estado and r["necessitaIrrigacao"]==(umidade<30),r
    print("OK:", estado)
assert len(api("GET",a+"/historico"))==3
api("PUT",a,{"nome":"Planta A editada","nomeEspecie":"Especie de teste","umidadeMinima":35,"umidadeIdeal":50,"umidadeMaxima":80})
assert api("GET",a)["nome"]=="Planta A editada"
api("DELETE",a+"/dispositivo")
api("PUT",b+f"/dispositivo/{DISP}")
assert api("GET",b+"/historico")==[]
pub("umidade",{"dispositivoId":DISP,"umidade":60,"bruto":2120})
wait_for(lambda:api("GET",b+"/historico"),lambda x:len(x)==1)
assert len(api("GET",a+"/historico"))==3
print("OK: historico isolado apos transferencia")
api("DELETE",b,expected=204)
api("GET",b,expected=404)
api("PUT",a+f"/dispositivo/{DISP}")
assert api("GET",a+"/estado")["estado"]=="SEM_LEITURA"
print("OK: exclusao logica, reutilizacao e leitura atual da nova associacao")
print("Todos os testes passaram. Dados ficticios mantidos para inspecao no H2.")
