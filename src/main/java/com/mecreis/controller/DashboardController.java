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

@RestController @RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyRole('ADMIN','MECANICO')")
public class DashboardController {
 private final DashboardService service;
 public DashboardController(DashboardService service){this.service=service;}

 @GetMapping public DashboardView resumo(){return service.resumo();}

}
