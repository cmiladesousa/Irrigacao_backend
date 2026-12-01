package com.exemplo.irrigacao_backend.service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
@Service
public class ClimaService {
 private final ObjectMapper mapper;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
 public record Previsao(boolean disponivel,Double temperaturaMaxima,Double probabilidadeChuva,String fonte,String mensagem){}
 public ClimaService(ObjectMapper m){mapper=m;}
 public Previsao consultar(Double lat,Double lon){
  if(lat==null||lon==null)return new Previsao(false,null,null,"Open-Meteo","Informe latitude e longitude");
  if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Coordenadas invalidas");
  try{
   String url="https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&daily=temperature_2m_max,precipitation_probability_max&timezone=auto&forecast_days=1";
   var r=http.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build(),HttpResponse.BodyHandlers.ofString());
   if(r.statusCode()!=200)throw new java.io.IOException("Servico indisponivel");
   var daily=mapper.readTree(r.body()).path("daily");var t=daily.path("temperature_2m_max").path(0);var chuva=daily.path("precipitation_probability_max").path(0);
   if(!t.isNumber()||!chuva.isNumber())throw new java.io.IOException("Previsao incompleta");
   return new Previsao(true,t.asDouble(),chuva.asDouble(),"Open-Meteo","Previsao para hoje");
  }catch(InterruptedException e){Thread.currentThread().interrupt();return indisponivel();}catch(Exception e){return indisponivel();}
 }
 private Previsao indisponivel(){return new Previsao(false,null,null,"Open-Meteo","Previsao indisponivel; monitoramento local continua funcionando");}
}
