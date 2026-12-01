package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="alertas")
public class Alerta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long plantaId;
 @Column(nullable=false) private Long usuarioId;
 @Column(nullable=false) private String tipo;
 @Column(nullable=false,length=500) private String mensagem;
 @Column(nullable=false) private Instant dataHora;
 private Instant lidoEm;
 protected Alerta(){}
 public Alerta(Long p,Long u,String tipo,String m){plantaId=p;usuarioId=u;this.tipo=tipo;mensagem=m;dataHora=Instant.now();}
 public void marcarLido(){if(lidoEm==null)lidoEm=Instant.now();}
 public Long getId(){return id;}public Long getPlantaId(){return plantaId;}public Long getUsuarioId(){return usuarioId;}public String getTipo(){return tipo;}public String getMensagem(){return mensagem;}public Instant getDataHora(){return dataHora;}public Instant getLidoEm(){return lidoEm;}
}
