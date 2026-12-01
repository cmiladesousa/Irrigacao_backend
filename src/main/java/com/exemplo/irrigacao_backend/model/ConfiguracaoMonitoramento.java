package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;

@Embeddable
public class ConfiguracaoMonitoramento {
 @Column(nullable=false) private int umidadeMinima;
 @Column(nullable=false) private int umidadeIdeal;
 @Column(nullable=false) private int umidadeMaxima;
 @Column(nullable=false) private int intervaloSegundos;
 protected ConfiguracaoMonitoramento() {}
 public ConfiguracaoMonitoramento(int minima,int ideal,int maxima,int intervalo){this.umidadeMinima=minima;this.umidadeIdeal=ideal;this.umidadeMaxima=maxima;this.intervaloSegundos=intervalo;}
 public int getUmidadeMinima(){return umidadeMinima;} public int getUmidadeIdeal(){return umidadeIdeal;} public int getUmidadeMaxima(){return umidadeMaxima;} public int getIntervaloSegundos(){return intervaloSegundos;}
}
