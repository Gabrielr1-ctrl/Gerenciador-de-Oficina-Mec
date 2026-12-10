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

@RestController @RequestMapping("/api/veiculos")
public class VeiculoController {
 private final VeiculoService service;
 public VeiculoController(VeiculoService service){this.service=service;}

 @GetMapping public Page<VeiculoView> listar(@RequestParam(required=false) Long clienteId,@PageableDefault(size=20) Pageable p){return service.listar(clienteId,p);}
 @GetMapping("/{id}") public VeiculoView buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public ResponseEntity<VeiculoView> criar(@Valid @RequestBody VeiculoInput d){var v=service.salvar(null,d);return ResponseEntity.created(URI.create("/api/veiculos/"+v.id())).body(v);}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MECANICO')") public VeiculoView atualizar(@PathVariable Long id,@Valid @RequestBody VeiculoInput d){return service.salvar(id,d);}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> excluir(@PathVariable Long id){service.excluir(id);return ResponseEntity.noContent().build();}

}
