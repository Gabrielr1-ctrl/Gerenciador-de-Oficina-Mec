package com.mecreis.service;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import com.mecreis.repository.*;
import com.mecreis.dto.Requests.*;
import com.mecreis.dto.Responses.*;
import com.mecreis.mapper.ModelMapper;
import com.mecreis.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;

@Service @Transactional(readOnly=true)
public class AcessoService {
 private final UsuarioRepository usuarios; public AcessoService(UsuarioRepository usuarios){this.usuarios=usuarios;}

 public Usuario atual(){
  String email=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
  return usuarios.findByEmailIgnoreCase(email).orElseThrow(()->new org.springframework.security.access.AccessDeniedException("Usuário inválido"));
 }
 public boolean cliente(){return atual().getPerfil()==Perfil.CLIENTE;}
 public Long clienteId(){var u=atual();if(u.getCliente()==null)throw new org.springframework.security.access.AccessDeniedException("Sem cliente vinculado");return u.getCliente().getId();}
 public void conferir(Veiculo v){if(cliente() && !v.getCliente().getId().equals(clienteId()))throw new org.springframework.security.access.AccessDeniedException("Veículo de outro cliente");}

}
