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
public class ServicoService {
 private final ServicoRepository repo;
 private final ItemServicoRepository itens;
 private final VeiculoService veiculos;
 private final UsuarioService usuarios;
 private final AgendamentoService agendamentos;
 private final EstoqueService estoque;
 private final AcessoService acesso; public ServicoService(ServicoRepository repo,ItemServicoRepository itens,VeiculoService veiculos,UsuarioService usuarios,AgendamentoService agendamentos,EstoqueService estoque,AcessoService acesso){this.repo=repo;this.itens=itens;this.veiculos=veiculos;this.usuarios=usuarios;this.agendamentos=agendamentos;this.estoque=estoque;this.acesso=acesso;}

 private Servico buscarEntidade(Long id){return repo.findById(id).orElseThrow(()->new NaoEncontradoException("Serviço"));}
 private Servico bloquear(Long id){return repo.bloquear(id).orElseThrow(()->new NaoEncontradoException("Serviço"));}
 private ServicoView view(Servico s){return ModelMapper.servico(s,itens.findByServicoIdOrderByIdAsc(s.getId()));}
 private void editavel(Servico s){if(s.getStatus()==StatusServico.CONCLUIDO || s.getStatus()==StatusServico.CANCELADO)throw new RegraNegocioException("Serviço encerrado não pode ser alterado.");}
 public ServicoView buscar(Long id){var s=buscarEntidade(id);acesso.conferir(s.getVeiculo());return view(s);}
 public Page<ServicoView> listar(StatusServico status,Pageable p){return (acesso.cliente()?(status==null?repo.findByVeiculoClienteId(acesso.clienteId(),p):repo.findByVeiculoClienteIdAndStatus(acesso.clienteId(),status,p)):status==null?repo.findAll(p):repo.findByStatus(status,p)).map(this::view);}
 private void preencher(Servico s,ServicoInput d){s.setVeiculo(veiculos.buscarEntidade(d.veiculoId()));s.setMecanico(usuarios.mecanico(d.mecanicoId()));s.setDescricao(d.descricao().strip());s.setDataHora(d.dataHora());s.setValorMaoObra(d.valorMaoObra());}
 @Transactional public ServicoView criar(ServicoInput d){var s=new Servico();preencher(s,d);s.setStatus(StatusServico.AGENDADO);return view(repo.save(s));}
 @Transactional public ServicoView atualizar(Long id,ServicoInput d){var s=bloquear(id);editavel(s);if(!s.getVeiculo().getId().equals(d.veiculoId()))throw new RegraNegocioException("Veículo da OS não pode ser trocado.");preencher(s,d);return view(s);}
 @Transactional public ServicoView converter(Long id,ConversaoInput d){
  var a=agendamentos.bloquear(id);if(a.getStatus()!=StatusAgendamento.CONFIRMADO)throw new RegraNegocioException("Somente agendamento confirmado pode gerar OS.");
  var s=new Servico();s.setVeiculo(a.getVeiculo());s.setMecanico(usuarios.mecanico(d.mecanicoId()));s.setAgendamento(a);s.setDescricao(a.getDescricao());s.setDataHora(a.getDataHora());s.setValorMaoObra(d.valorMaoObra());s.setStatus(StatusServico.AGENDADO);
  a.setStatus(StatusAgendamento.CONVERTIDO);return view(repo.save(s));
 }
 @Transactional public ServicoView status(Long id,ServicoStatus d){
  var s=bloquear(id);editavel(s);var proximo=d.status();
  boolean valido=proximo==StatusServico.CANCELADO || (s.getStatus()==StatusServico.AGENDADO && proximo==StatusServico.EM_ANDAMENTO) || (s.getStatus()==StatusServico.EM_ANDAMENTO && proximo==StatusServico.CONCLUIDO);
  if(!valido)throw new RegraNegocioException("Transição de status inválida.");
  if(proximo==StatusServico.CANCELADO){
   // Ordem de bloqueio determinística para devoluções com várias peças.
   var lista=new ArrayList<>(itens.findByServicoIdOrderByIdAsc(id));lista.sort(Comparator.comparing(i->i.getPeca().getId()));
   for(var i:lista)estoque.registrar(i.getPeca().getId(),TipoMovimentacao.ENTRADA,i.getQuantidade(),"Estorno por cancelamento da OS "+id,s);
  }
  s.setStatus(proximo);if(proximo==StatusServico.CONCLUIDO)s.setConcluidoEm(LocalDateTime.now());return view(s);
 }
 @Transactional public ServicoView adicionarItem(Long id,ItemInput d){
  var s=bloquear(id);editavel(s);var mov=estoque.registrar(d.pecaId(),TipoMovimentacao.SAIDA,d.quantidade(),"Consumo na OS "+id,s);
  var i=new ItemServico();i.setServico(s);i.setPeca(mov.getPeca());i.setQuantidade(d.quantidade());i.setPrecoUnitario(mov.getPeca().getPrecoUnitario());itens.saveAndFlush(i);return view(s);
 }
 @Transactional public void removerItem(Long id,Long itemId){
  var s=bloquear(id);editavel(s);var i=itens.findById(itemId).orElseThrow(()->new NaoEncontradoException("Item"));
  if(!i.getServico().getId().equals(id))throw new NaoEncontradoException("Item da OS");
  estoque.registrar(i.getPeca().getId(),TipoMovimentacao.ENTRADA,i.getQuantidade(),"Remoção de item da OS "+id,s);itens.delete(i);
 }

}
