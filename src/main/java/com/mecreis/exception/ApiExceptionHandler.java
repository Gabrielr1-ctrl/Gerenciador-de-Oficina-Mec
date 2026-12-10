package com.mecreis.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.*;
import org.springframework.dao.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import jakarta.validation.ConstraintViolationException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 public record Erro(Instant timestamp,int status,String mensagem,String caminho,Map<String,String> campos) {}
 private ResponseEntity<Erro> resposta(HttpStatus status,String msg,HttpServletRequest req,Map<String,String> campos) {
  return ResponseEntity.status(status).body(new Erro(Instant.now(),status.value(),msg,req.getRequestURI(),campos));
 }
 @ExceptionHandler(NaoEncontradoException.class) ResponseEntity<Erro> naoEncontrado(NaoEncontradoException e,HttpServletRequest r){return resposta(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of());}
 @ExceptionHandler(RegraNegocioException.class) ResponseEntity<Erro> regra(RegraNegocioException e,HttpServletRequest r){return resposta(HttpStatus.CONFLICT,e.getMessage(),r,Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Erro> validacao(MethodArgumentNotValidException e,HttpServletRequest r){
  Map<String,String> erros=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(f->erros.put(f.getField(),f.getDefaultMessage()));
  return resposta(HttpStatus.BAD_REQUEST,"Dados inválidos.",r,erros);
 }
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,ConstraintViolationException.class,org.springframework.data.mapping.PropertyReferenceException.class}) ResponseEntity<Erro> formato(Exception e,HttpServletRequest r){return resposta(HttpStatus.BAD_REQUEST,"Corpo, parâmetro ou tipo de dado inválido.",r,Map.of());}
 @ExceptionHandler({DataIntegrityViolationException.class,OptimisticLockingFailureException.class,PessimisticLockingFailureException.class}) ResponseEntity<Erro> conflito(Exception e,HttpServletRequest r){return resposta(HttpStatus.CONFLICT,"Registro duplicado, em uso ou alterado simultaneamente. Atualize os dados e tente novamente.",r,Map.of());}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<Erro> proibido(Exception e,HttpServletRequest r){return resposta(HttpStatus.FORBIDDEN,"Acesso não permitido.",r,Map.of());}
}
