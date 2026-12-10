package com.mecreis.controller;
import com.mecreis.service.*;
import com.mecreis.dto.Requests.*;
import com.mecreis.dto.Responses.*;
import com.mecreis.model.enums.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import jakarta.validation.Valid;
import java.net.URI;

@RestController @RequestMapping("/api/usuarios")
public class UsuarioController {
 private final UsuarioService service;
 public UsuarioController(UsuarioService service){this.service=service;}

 @GetMapping("/mecanicos") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public Page<UsuarioView> mecanicos(@PageableDefault(size=20) Pageable p){return service.mecanicos(p);}
 @GetMapping @PreAuthorize("hasRole('ADMIN')") public Page<UsuarioView> listar(@PageableDefault(size=20) Pageable p){return service.listar(p);}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<UsuarioView> criar(@Valid @RequestBody UsuarioInput d){var u=service.criar(d);return ResponseEntity.created(URI.create("/api/usuarios")).body(u);}

}
