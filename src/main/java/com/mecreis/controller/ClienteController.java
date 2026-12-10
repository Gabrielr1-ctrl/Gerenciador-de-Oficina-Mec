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

@RestController @RequestMapping("/api/clientes")
@PreAuthorize("hasAnyRole('ADMIN','MECANICO')")
public class ClienteController {
 private final ClienteService service;
 public ClienteController(ClienteService service){this.service=service;}

 @GetMapping public Page<ClienteView> listar(@RequestParam(defaultValue="") String nome,@PageableDefault(size=20) Pageable p){return service.listar(nome,p);}
 @GetMapping("/{id}") public ClienteView buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping public ResponseEntity<ClienteView> criar(@Valid @RequestBody ClienteInput d){var v=service.salvar(null,d);return ResponseEntity.created(URI.create("/api/clientes/"+v.id())).body(v);}
 @PutMapping("/{id}") public ClienteView atualizar(@PathVariable Long id,@Valid @RequestBody ClienteInput d){return service.salvar(id,d);}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> excluir(@PathVariable Long id){service.excluir(id);return ResponseEntity.noContent().build();}

}
