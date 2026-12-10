package com.mecreis.controller;
import com.mecreis.service.UsuarioService;
import com.mecreis.dto.Responses.UsuarioView;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UsuarioService service;
 private final AuthenticationManager manager;
 private final SecurityContextRepository contexts;
 public AuthController(UsuarioService service, AuthenticationManager manager, SecurityContextRepository contexts){
  this.service=service;this.manager=manager;this.contexts=contexts;
 }
 public record LoginInput(@NotBlank @Email String email,@NotBlank @Size(max=128) String senha) {}
 @GetMapping("/csrf") public Map<String,String> csrf(CsrfToken token){return Map.of("headerName",token.getHeaderName(),"token",token.getToken());}
 @PostMapping("/login") public ResponseEntity<?> entrar(@Valid @RequestBody LoginInput d,HttpServletRequest request,HttpServletResponse response){
  try {
   var auth=manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(d.email().strip(),d.senha()));
   if(request.getSession(false)!=null)request.changeSessionId();
   var context=SecurityContextHolder.createEmptyContext();context.setAuthentication(auth);
   SecurityContextHolder.setContext(context);contexts.saveContext(context,request,response);
   return ResponseEntity.ok(service.atual());
  } catch(AuthenticationException e){return ResponseEntity.status(401).body(Map.of("mensagem","E-mail ou senha inválidos."));}
 }
 @GetMapping("/me") public UsuarioView atual(){return service.atual();}
}
