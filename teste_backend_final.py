#!/usr/bin/env python3
"""Integracao MQTT + HTTP com dispositivo ficticio. Nao aciona hardware real."""
import json, os, subprocess, time, uuid, urllib.request, urllib.error
BASE='http://localhost:8080/api'; USER=os.environ.get('MQTT_USERNAME','admin'); PASSWORD=os.environ.get('MQTT_PASSWORD')
if not PASSWORD: raise SystemExit('Exporte MQTT_PASSWORD antes de executar.')
S=uuid.uuid4().hex; DISP='ESP32_TESTE_'+S[:12]; SESSAO=S[:16]; TOKEN=None
MQ=['-h','localhost','-p','1883','-u',USER,'-P',PASSWORD]
def api(method,path,data=None,expected=200,token='default'):
    t=TOKEN if token=='default' else token
    headers={'Content-Type':'application/json'}
    if t: headers['Authorization']='Bearer '+t
    req=urllib.request.Request(BASE+path,data=None if data is None else json.dumps(data).encode(),method=method,headers=headers)
    try:
        with urllib.request.urlopen(req,timeout=12) as r: code,body=r.status,r.read()
    except urllib.error.HTTPError as e: code,body=e.code,e.read()
    assert code in (expected if isinstance(expected,tuple) else (expected,)),(method,path,code,body.decode())
    return json.loads(body) if body else None
def pub(suffix,data):
    subprocess.run(['mosquitto_pub',*MQ,'-q','1','-t',f'irrigacao/{DISP}/{suffix}','-m',json.dumps(data)],check=True,timeout=10)
def wait(fn,pred):
    end=time.monotonic()+8
    while time.monotonic()<end:
        x=fn()
        if pred(x): return x
        time.sleep(.2)
    raise AssertionError(('Timeout',x))
def state(seq=0,ini=0,on=False,reason='CONECTADO',duration=0,interval=5):
    pub('bomba/estado',dict(dispositivoId=DISP,sessao=SESSAO,seq=seq,seqInicio=ini,ligada=on,motivo=reason,duracaoMs=duration,intervaloSegundos=interval))
def capture(suffix,fn):
    proc=subprocess.Popen(['mosquitto_sub',*MQ,'-q','1','-t',f'irrigacao/{DISP}/{suffix}','-C','1','-W','8'],stdout=subprocess.PIPE,stderr=subprocess.PIPE,text=True)
    try:
        time.sleep(.6)
        result=fn(); out,err=proc.communicate(timeout=10)
        assert proc.returncode==0,(out,err)
        return result,json.loads(out)
    finally:
        if proc.poll() is None: proc.kill();proc.communicate()
def signup(prefix):
    email=f'{prefix}-{S}@example.com'; pwd=uuid.uuid4().hex
    u=api('POST','/usuarios',dict(nome=prefix,email=email,senha=pwd),201,token=None)
    assert 'senha' not in u and 'senhaHash' not in u
    login=api('POST','/auth/login',dict(email=email,senha=pwd),token=None)
    api('POST','/auth/login',dict(email=email,senha='senha-incorreta'),401,token=None)
    return u['id'],login['token']
uid,TOKEN=signup('Teste'); uid2,t2=signup('Outro'); root=f'/usuarios/{uid}';
api('GET',root+'/plantas',expected=401,token=None);api('GET',root+'/plantas',expected=403,token=t2)
api('POST',root+'/dispositivos',{'identificador':DISP},201)
p=api('POST',root+'/plantas',{'nome':'Planta teste','nomeEspecie':'Manjericao','intervaloSegundos':10},201); path=root+'/plantas/'+str(p['id'])
api('PUT',path+'/dispositivo/'+DISP)
api('GET',f'/dispositivos/{DISP}/estado',expected=403,token=t2)
print('OK: login, token, acesso negado e cadastro')
state(); wait(lambda:api('GET',f'/dispositivos/{DISP}/estado',expected=(200,404)),lambda e:bool(e and e.get('online')))
for um,br in [(20,2840),(21,2822)]: pub('umidade',{'dispositivoId':DISP,'umidade':um,'bruto':br})
wait(lambda:api('GET',path+'/estado'),lambda e:e['umidade']==21)
alerts=api('GET',root+'/alertas'); assert len(alerts)==1 and alerts[0]['tipo']=='BAIXA_UMIDADE',alerts
api('PUT',root+'/alertas/'+str(alerts[0]['id'])+'/lido',expected=204)
assert api('GET',root+'/alertas')[0]['lidoEm'] is not None
print('OK: alerta persistente sem repeticao e marcacao como lido')
state(); wait(lambda:api('GET',f'/dispositivos/{DISP}/estado',expected=(200,404)),lambda e:bool(e and e.get('online')))
cmd='/irrigacao/'+DISP
r,msg=capture('bomba/comando',lambda:api('POST',cmd+'/ligar',expected=202));assert msg=={'acao':'ON','sessao':SESSAO,'seq':r['seq']},msg
state(r['seq'],r['seq'],True,'COMANDO_ON'); wait(lambda:api('GET',cmd+'/comando'),lambda e:e['status']=='CONFIRMADO')
api('POST',cmd+'/ligar',expected=409)
off,msg=capture('bomba/comando',lambda:api('POST',cmd+'/desligar',expected=202));assert msg['acao']=='OFF' and msg['seq']==off['seq'],msg
state(off['seq'],r['seq'],False,'COMANDO_OFF',1200)
wait(lambda:api('GET',cmd+'/comando'),lambda e:e['status']=='CONFIRMADO')
h=api('GET',path+'/irrigacoes');assert len(h)==1 and h[0]['status']=='CONCLUIDA' and h[0]['duracaoMs']==1200 and h[0]['tipo']=='MANUAL',h
print('OK: ON/OFF publicados, confirmados e historico persistido')
rconf,msg=capture('config',lambda:api('POST',path+'/monitoramento/sincronizar',expected=202));assert msg['intervaloSegundos']==10
state(off['seq'],r['seq'],False,'COMANDO_OFF',1200,10)
wait(lambda:api('GET',path+'/monitoramento'),lambda e:e['sincronizado'])
print('OK: configuracao remota confirmada por estado')
assert api('GET',path+'/automatico')['habilitado']==False
assert api('GET',path+'/clima')['disponivel']==False
assert api('GET',path+'/recomendacoes')['recomendacoes']
api('POST','/auth/logout',expected=204);api('GET',path,expected=401)
print('OK: modo automatico desativado, recomendacoes locais e logout')
print('Todos os testes do roteiro passaram. Dados ficticios mantidos no H2.')
