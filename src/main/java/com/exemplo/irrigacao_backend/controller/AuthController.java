package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth;public AuthController(AuthService a){auth=a;}
 public record Credenciais(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=128) String senha){}
 @PostMapping("/login") public AuthService.Login login(@Valid @RequestBody Credenciais c){return auth.login(c.email(),c.senha());}
 @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void sair(@RequestHeader("Authorization") String token){auth.sair(token);}
}
