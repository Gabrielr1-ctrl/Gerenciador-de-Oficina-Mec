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
@PreAuthorize("hasAnyRole('ADMIN','MECANICO')")
public class ConversaoController {
 private final ServicoService service;
 public ConversaoController(ServicoService service){this.service=service;}

 @PostMapping("/{id}/servico") public ResponseEntity<ServicoView> converter(@PathVariable Long id,@Valid @RequestBody ConversaoInput d){var s=service.converter(id,d);return ResponseEntity.created(URI.create("/api/servicos/"+s.id())).body(s);}

}
