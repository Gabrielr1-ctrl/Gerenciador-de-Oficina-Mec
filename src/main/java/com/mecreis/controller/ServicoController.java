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

@RestController @RequestMapping("/api/servicos")
public class ServicoController {
 private final ServicoService service;
 public ServicoController(ServicoService service){this.service=service;}

 @GetMapping public Page<ServicoView> listar(@RequestParam(required=false) StatusServico status,@PageableDefault(size=20) Pageable p){return service.listar(status,p);}
 @GetMapping("/{id}") public ServicoView buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ResponseEntity<ServicoView> criar(@Valid @RequestBody ServicoInput d){var s=service.criar(d);return ResponseEntity.created(URI.create("/api/servicos/"+s.id())).body(s);}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ServicoView atualizar(@PathVariable Long id,@Valid @RequestBody ServicoInput d){return service.atualizar(id,d);}
 @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ServicoView status(@PathVariable Long id,@Valid @RequestBody ServicoStatus d){return service.status(id,d);}
 @PostMapping("/{id}/itens") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ServicoView adicionarItem(@PathVariable Long id,@Valid @RequestBody ItemInput d){return service.adicionarItem(id,d);}
 @DeleteMapping("/{id}/itens/{itemId}") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ResponseEntity<Void> removerItem(@PathVariable Long id,@PathVariable Long itemId){service.removerItem(id,itemId);return ResponseEntity.noContent().build();}

}
