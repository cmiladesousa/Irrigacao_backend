package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="plantas")
public class Planta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nome;
 @Column(nullable=false,length=120) private String nomeEspecie;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="especie_id") private Especie especie;
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="dispositivo_id",unique=true) private DispositivoIoT dispositivo;
 @Embedded private ConfiguracaoMonitoramento configuracao;
 private Instant associadoEm;
 private Boolean automatico;
 public boolean isAutomatico(){return Boolean.TRUE.equals(automatico);}
 public void configurarAutomatico(boolean ativo){automatico=ativo;}
 @Column(nullable=false) private boolean ativa=true;
 protected Planta() {}
 public Planta(Usuario usuario,String nome,String nomeEspecie,Especie especie,ConfiguracaoMonitoramento configuracao){this.usuario=usuario;editar(nome,nomeEspecie,especie,configuracao);}
 public void editar(String nome,String nomeEspecie,Especie especie,ConfiguracaoMonitoramento configuracao){this.nome=nome;this.nomeEspecie=nomeEspecie;this.especie=especie;this.configuracao=configuracao;}
 public void associar(DispositivoIoT dispositivo){if(this.dispositivo!=null && dispositivo!=null && this.dispositivo.getIdentificador().equals(dispositivo.getIdentificador()))return;this.automatico=false;this.dispositivo=dispositivo;this.associadoEm=dispositivo==null?null:Instant.now();}
 public Instant getAssociadoEm(){return associadoEm;}
 public void excluir(){this.ativa=false;associar(null);}
 public Long getId(){return id;} public String getNome(){return nome;} public String getNomeEspecie(){return nomeEspecie;} public Usuario getUsuario(){return usuario;} public Especie getEspecie(){return especie;} public DispositivoIoT getDispositivo(){return dispositivo;} public ConfiguracaoMonitoramento getConfiguracao(){return configuracao;}
}
