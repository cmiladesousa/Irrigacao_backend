package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.security.SecureRandom;
@Service
public class AuthService {
 private final UsuarioRepository usuarios; private final SenhaService senhas;
 private final SecureRandom random=new SecureRandom();
 private final Map<String,Sessao> tokens=new ConcurrentHashMap<>();
 private record Sessao(Long uid,Instant expira){}
 public record Login(Long usuarioId,String nome,String token,Instant expiraEm){}
 public AuthService(UsuarioRepository u,SenhaService s){usuarios=u;senhas=s;}
 public Login login(String email,String senha){
  var u=usuarios.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElse(null);
  if(u==null||!senhas.verificar(senha,u.hashParaVerificacao()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciais invalidas");
  tokens.entrySet().removeIf(e->!e.getValue().expira().isAfter(Instant.now()));
  byte[] bytes=new byte[32];random.nextBytes(bytes);String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  Instant expira=Instant.now().plusSeconds(86400);tokens.put(token,new Sessao(u.getId(),expira));return new Login(u.getId(),u.getNome(),token,expira);
 }
 public Long autenticar(String header){if(header==null||!header.startsWith("Bearer "))return null;String token=header.substring(7);var s=tokens.get(token);if(s==null)return null;if(!s.expira().isAfter(Instant.now())){tokens.remove(token,s);return null;}return s.uid();}
 public void sair(String header){if(header!=null&&header.startsWith("Bearer "))tokens.remove(header.substring(7));}
}
