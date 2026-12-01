package com.exemplo.irrigacao_backend.model;

import jakarta.persistence.*;

@Entity @Table(name="dispositivos_iot")
public class DispositivoIoT {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=64) private String identificador;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 protected DispositivoIoT() {}
 public DispositivoIoT(String identificador,Usuario usuario){this.identificador=identificador;this.usuario=usuario;}
 public Long getId(){return id;} public String getIdentificador(){return identificador;} public Usuario getUsuario(){return usuario;}
}
