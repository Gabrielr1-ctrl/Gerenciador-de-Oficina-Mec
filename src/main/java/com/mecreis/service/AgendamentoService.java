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
public class AgendamentoService {
 private final AgendamentoRepository repo;
 private final VeiculoService veiculos;
 private final AcessoService acesso; public AgendamentoService(AgendamentoRepository repo,VeiculoService veiculos,AcessoService acesso){this.repo=repo;this.veiculos=veiculos;this.acesso=acesso;}

 public Agendamento bloquear(Long id){return repo.bloquear(id).orElseThrow(()->new NaoEncontradoException("Agendamento"));}
 public Page<AgendamentoView> listar(Pageable p){return (acesso.cliente()?repo.findByVeiculoClienteId(acesso.clienteId(),p):repo.findAll(p)).map(ModelMapper::agendamento);}
 public AgendamentoView buscar(Long id){var a=repo.findById(id).orElseThrow(()->new NaoEncontradoException("Agendamento"));acesso.conferir(a.getVeiculo());return ModelMapper.agendamento(a);}
 @Transactional public AgendamentoView criar(AgendamentoInput d){
  var v=veiculos.buscarEntidade(d.veiculoId());acesso.conferir(v);var a=new Agendamento();a.setVeiculo(v);a.setDataHora(d.dataHora());a.setDescricao(d.descricao().strip());a.setStatus(acesso.cliente()?StatusAgendamento.SOLICITADO:StatusAgendamento.CONFIRMADO);return ModelMapper.agendamento(repo.save(a));
 }
 @Transactional public AgendamentoView alterarStatus(Long id,AgendamentoStatus d){
  var a=bloquear(id);acesso.conferir(a.getVeiculo());
  if(acesso.cliente() && d.status()!=StatusAgendamento.CANCELADO)throw new org.springframework.security.access.AccessDeniedException("Cliente só pode cancelar");
  if(a.getStatus()==StatusAgendamento.CONVERTIDO || a.getStatus()==StatusAgendamento.CANCELADO)throw new RegraNegocioException("Agendamento encerrado.");
  if(d.status()!=StatusAgendamento.CONFIRMADO && d.status()!=StatusAgendamento.CANCELADO)throw new RegraNegocioException("Confirme ou cancele; para converter use a rota /servico.");
  a.setStatus(d.status());return ModelMapper.agendamento(a);
 }

}
