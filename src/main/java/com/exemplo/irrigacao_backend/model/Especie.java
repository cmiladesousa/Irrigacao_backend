package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;

@Entity @Table(name="especies")
public class Especie {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String nomePopular;
 @Column(length=120) private String nomeCientifico;
 @Column(length=1000) private String descricao;
 private Integer umidadeMinima;
 private Integer umidadeIdeal;
 private Integer umidadeMaxima;
 protected Especie() {}
 public Especie(String nomePopular,String nomeCientifico,String descricao,Integer minima,Integer ideal,Integer maxima){this.nomePopular=nomePopular;this.nomeCientifico=nomeCientifico;this.descricao=descricao;this.umidadeMinima=minima;this.umidadeIdeal=ideal;this.umidadeMaxima=maxima;}
 public Long getId(){return id;} public String getNomePopular(){return nomePopular;} public String getNomeCientifico(){return nomeCientifico;} public String getDescricao(){return descricao;}
 public Integer getUmidadeMinima(){return umidadeMinima;} public Integer getUmidadeIdeal(){return umidadeIdeal;} public Integer getUmidadeMaxima(){return umidadeMaxima;}
}
