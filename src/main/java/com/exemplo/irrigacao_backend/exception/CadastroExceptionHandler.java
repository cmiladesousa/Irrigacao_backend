package com.exemplo.irrigacao_backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice(assignableTypes=com.exemplo.irrigacao_backend.controller.CadastroController.class)
public class CadastroExceptionHandler {
 @ExceptionHandler(DataIntegrityViolationException.class)
 public ResponseEntity<Map<String,String>> conflito(DataIntegrityViolationException e){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Conflito de integridade: verifique se o registro ou associacao ja existe"));}
}
