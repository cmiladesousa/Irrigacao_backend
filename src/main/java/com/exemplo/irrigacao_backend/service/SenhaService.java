package com.exemplo.irrigacao_backend.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
@Service
public class SenhaService {
 private static final int ITERACOES=600000;
 private final SecureRandom random=new SecureRandom();
 public boolean verificar(String senha,String salvo){
  try {String[] partes=salvo.split("\\$",-1); if(partes.length!=4||!partes[0].equals("pbkdf2-sha256")||!partes[1].equals("600000"))return false;
   var spec=new PBEKeySpec(senha.toCharArray(),Base64.getDecoder().decode(partes[2]),ITERACOES,256);
   try{return java.security.MessageDigest.isEqual(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(),Base64.getDecoder().decode(partes[3]));}finally{spec.clearPassword();}
  }catch(GeneralSecurityException|IllegalArgumentException e){return false;}
 }
 public String gerarHash(String senha){
  byte[] salt=new byte[16];random.nextBytes(salt);
  PBEKeySpec spec=new PBEKeySpec(senha.toCharArray(),salt,ITERACOES,256);
  try {byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
   return "pbkdf2-sha256$"+ITERACOES+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(hash);
  }catch(GeneralSecurityException e){throw new IllegalStateException("Falha ao proteger senha",e);}finally{spec.clearPassword();}
 }
}
