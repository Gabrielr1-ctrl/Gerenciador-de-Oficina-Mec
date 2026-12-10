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
public class UsuarioService {
 private final UsuarioRepository repo;
 private final ClienteService clientes;
 private final org.springframework.security.crypto.password.PasswordEncoder encoder;
 private final AcessoService acesso; public UsuarioService(UsuarioRepository repo,ClienteService clientes,org.springframework.security.crypto.password.PasswordEncoder encoder,AcessoService acesso){this.repo=repo;this.clientes=clientes;this.encoder=encoder;this.acesso=acesso;}

 public Usuario mecanico(Long id){if(id==null)return null;var u=repo.findById(id).orElseThrow(()->new NaoEncontradoException("Mecânico"));if(u.getPerfil()!=Perfil.MECANICO)throw new RegraNegocioException("O usuário informado não é mecânico.");return u;}
 public UsuarioView atual(){return ModelMapper.usuario(acesso.atual());}
 public Page<UsuarioView> mecanicos(Pageable p){return repo.findByPerfil(Perfil.MECANICO,p).map(ModelMapper::usuario);}
 public Page<UsuarioView> listar(Pageable p){return repo.findAll(p).map(ModelMapper::usuario);}
 @Transactional public UsuarioView criar(UsuarioInput d){
  String email=d.email().strip().toLowerCase(Locale.ROOT);
  if(repo.existsByEmailIgnoreCase(email))throw new RegraNegocioException("E-mail já cadastrado.");
  if(d.senha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new RegraNegocioException("Senha excede 72 bytes UTF-8.");
  if((d.perfil()==Perfil.CLIENTE)!=(d.clienteId()!=null))throw new RegraNegocioException("Vincule clienteId somente ao perfil CLIENTE; nesse perfil ele é obrigatório.");
  var u=new Usuario();u.setNome(d.nome().strip());u.setEmail(email);u.setSenha(encoder.encode(d.senha()));u.setPerfil(d.perfil());
  if(d.clienteId()!=null)u.setCliente(clientes.buscarEntidade(d.clienteId()));return ModelMapper.usuario(repo.save(u));
 }

}
