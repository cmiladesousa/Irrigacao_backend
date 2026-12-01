package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="irrigacoes_comandos",uniqueConstraints=@UniqueConstraint(columnNames={"dispositivo_id","sessao","seq"}))
public class Irrigacao {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="dispositivo_id",nullable=false,length=64) private String dispositivoId;
 @Column(nullable=false,length=16) private String sessao;
 @Column(nullable=false) private long seq;
 private Long plantaId; @Column(nullable=false) private Long usuarioId;
 @Column(nullable=false) private String acao; @Column(nullable=false) private String tipo;
 @Column(nullable=false) private Instant solicitadoEm;
 private Instant inicio; private Instant fim; private Long duracaoMs;
 @Column(nullable=false) private String status="AGUARDANDO_CONFIRMACAO"; private String motivo;
 protected Irrigacao(){}
 public Irrigacao(String d,String s,long q,Long p,Long u,String a,String t){dispositivoId=d;sessao=s;seq=q;plantaId=p;usuarioId=u;acao=a;tipo=t;solicitadoEm=Instant.now();}
 public void envioIncerto(){if(status.equals("AGUARDANDO_CONFIRMACAO"))status="ENVIO_INCERTO";}
 public void expirar(){if(status.equals("AGUARDANDO_CONFIRMACAO"))status="SEM_CONFIRMACAO";}
 public void encerrarSessao(){if(fim==null&&!status.equals("RECUSADO")&&!status.equals("CONFIRMADO"))status="SESSAO_ENCERRADA";}
 public void confirmarInicio(boolean ligada,long duracao,String motivo,Instant agora){if(fim!=null)return;status=ligada?"EM_EXECUCAO":"CONCLUIDA";this.motivo=motivo;duracaoMs=duracao;if(inicio==null)inicio=agora.minusMillis(duracao);if(!ligada)fim=agora;}
 public void confirmarOff(String motivo){status="CONFIRMADO";this.motivo=motivo;}
 public void recusar(String motivo){if(inicio==null){status="RECUSADO";this.motivo=motivo;}}
 public Long getId(){return id;} public String getDispositivoId(){return dispositivoId;} public String getSessao(){return sessao;} public long getSeq(){return seq;} public Long getPlantaId(){return plantaId;} public Long getUsuarioId(){return usuarioId;} public String getAcao(){return acao;} public String getTipo(){return tipo;} public Instant getSolicitadoEm(){return solicitadoEm;} public Instant getInicio(){return inicio;} public Instant getFim(){return fim;} public Long getDuracaoMs(){return duracaoMs;} public String getStatus(){return status.equals("AGUARDANDO_CONFIRMACAO")&&Instant.now().isAfter(solicitadoEm.plusSeconds(10))?"SEM_CONFIRMACAO":status;} public String getMotivo(){return motivo;}
}
