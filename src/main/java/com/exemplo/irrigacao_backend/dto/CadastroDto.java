package com.exemplo.irrigacao_backend.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
public final class CadastroDto {
 private CadastroDto() {}
 public record NovoUsuario(@NotBlank @Size(max=120) String nome,@NotBlank @Email @Size(max=254) String email,@NotNull @Size(min=8,max=128) String senha) {}
 public record UsuarioResposta(Long id,String nome,String email) {}
 public record NovaEspecie(@NotBlank @Size(max=120) String nomePopular,@Size(max=120) String nomeCientifico,@Size(max=1000) String descricao,@Min(0) @Max(100) Integer umidadeMinima,@Min(0) @Max(100) Integer umidadeIdeal,@Min(0) @Max(100) Integer umidadeMaxima) {}
 public record EspecieResposta(Long id,String nomePopular,String nomeCientifico,String descricao,Integer umidadeMinima,Integer umidadeIdeal,Integer umidadeMaxima) {}
 public record NovoDispositivo(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,64}") String identificador) {}
 public record DispositivoResposta(Long id,String identificador,Long usuarioId,boolean online,Boolean bombaLigada,Instant ultimoContato) {}
 public record DadosPlanta(@NotBlank @Size(max=120) String nome,@Size(max=120) String nomeEspecie, @Positive Long especieId,@Min(0) @Max(100) Integer umidadeMinima,@Min(0) @Max(100) Integer umidadeIdeal,@Min(0) @Max(100) Integer umidadeMaxima,@Min(5) @Max(3600) Integer intervaloSegundos) {}
 public record PlantaResposta(Long id,Long usuarioId,String nome,String nomeEspecie,Long especieId,String dispositivoId,int umidadeMinima,int umidadeIdeal,int umidadeMaxima,int intervaloSegundos) {}
 public record EstadoPlanta(Long plantaId,String dispositivoId,boolean online,Boolean bombaLigada,Integer umidade,Instant dataHora,boolean leituraDesatualizada,String estado,Boolean necessitaIrrigacao) {}
}
