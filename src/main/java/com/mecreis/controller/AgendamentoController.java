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

@RestController @RequestMapping("/api/agendamentos")
public class AgendamentoController {
 private final AgendamentoService service;
 public AgendamentoController(AgendamentoService service){this.service=service;}

 @GetMapping public Page<AgendamentoView> listar(@PageableDefault(size=20) Pageable p){return service.listar(p);}
 @GetMapping("/{id}") public AgendamentoView buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping public ResponseEntity<AgendamentoView> criar(@Valid @RequestBody AgendamentoInput d){var a=service.criar(d);return ResponseEntity.created(URI.create("/api/agendamentos/"+a.id())).body(a);}
 @PatchMapping("/{id}/status") public AgendamentoView status(@PathVariable Long id,@Valid @RequestBody AgendamentoStatus d){return service.alterarStatus(id,d);}

}
