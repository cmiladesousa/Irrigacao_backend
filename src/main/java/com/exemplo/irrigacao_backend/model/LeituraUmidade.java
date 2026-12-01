package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;

import java.time.Instant;
@Entity @Table(name="leituras_umidade")
public class LeituraUmidade {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String dispositivoId;
 // Coluna nova, opcional, para preservar registros da etapa anterior.
 @Column(name="planta_id") private Long plantaId;
 @Column(nullable=false) private Integer umidade;
 @Column(nullable=false) private Integer bruto;
 @Column(nullable=false) private Instant dataHora;
 public LeituraUmidade() {}
 public LeituraUmidade(String dispositivoId,Integer umidade,Integer bruto){this(dispositivoId,umidade,bruto,null);}
 public LeituraUmidade(String dispositivoId,Integer umidade,Integer bruto,Long plantaId){this.dispositivoId=dispositivoId;this.umidade=umidade;this.bruto=bruto;this.plantaId=plantaId;this.dataHora=Instant.now();}
 public Long getId(){return id;} public String getDispositivoId(){return dispositivoId;} public Long getPlantaId(){return plantaId;} public Integer getUmidade(){return umidade;} public Integer getBruto(){return bruto;} public Instant getDataHora(){return dataHora;}
}
