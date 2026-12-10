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

@RestController @RequestMapping("/api/estoque")
@PreAuthorize("hasAnyRole('ADMIN','MECANICO')")
public class EstoqueController {
 private final EstoqueService service;
 public EstoqueController(EstoqueService service){this.service=service;}

 @GetMapping("/pecas") public Page<PecaView> listar(@RequestParam(defaultValue="") String descricao,@PageableDefault(size=20) Pageable p){return service.listar(descricao,p);}
 @GetMapping("/pecas/{id}") public PecaView buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping("/pecas") public ResponseEntity<PecaView> criar(@Valid @RequestBody PecaInput d){var p=service.salvar(null,d);return ResponseEntity.created(URI.create("/api/estoque/pecas/"+p.id())).body(p);}
 @PutMapping("/pecas/{id}") public PecaView atualizar(@PathVariable Long id,@Valid @RequestBody PecaInput d){return service.salvar(id,d);}
 @PostMapping("/pecas/{id}/movimentacoes") public ResponseEntity<MovimentacaoView> movimentar(@PathVariable Long id,@Valid @RequestBody MovimentacaoInput d){var m=service.movimentar(id,d);return ResponseEntity.created(URI.create("/api/estoque/movimentacoes")).body(m);}
 @GetMapping("/movimentacoes") public Page<MovimentacaoView> historico(@RequestParam(required=false) Long pecaId,@PageableDefault(size=20,sort="id",direction=Sort.Direction.DESC) Pageable p){return service.historico(pecaId,p);}

}
