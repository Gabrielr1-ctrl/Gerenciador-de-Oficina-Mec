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
public class EstoqueService {
 private final PecaRepository repo;
 private final MovimentacaoEstoqueRepository movimentos;
 private final AcessoService acesso; public EstoqueService(PecaRepository repo,MovimentacaoEstoqueRepository movimentos,AcessoService acesso){this.repo=repo;this.movimentos=movimentos;this.acesso=acesso;}

 public Peca buscarEntidade(Long id){return repo.findById(id).orElseThrow(()->new NaoEncontradoException("Peça"));}
 public Page<PecaView> listar(String descricao,Pageable p){return repo.findByDescricaoContainingIgnoreCase(descricao,p).map(ModelMapper::peca);}
 public PecaView buscar(Long id){return ModelMapper.peca(buscarEntidade(id));}
 @Transactional public PecaView salvar(Long id,PecaInput d){
  var p=id==null?new Peca():repo.bloquear(id).orElseThrow(()->new NaoEncontradoException("Peça"));
  String codigo=d.codigo().strip().toUpperCase(Locale.ROOT);
  if(!codigo.equals(p.getCodigo()) && repo.existsByCodigo(codigo))throw new RegraNegocioException("Código já cadastrado.");
  p.setCodigo(codigo);p.setDescricao(d.descricao().strip());p.setCategoria(d.categoria().strip());p.setEstoqueMinimo(d.estoqueMinimo());p.setPrecoUnitario(d.precoUnitario());
  if(id==null)p.setQuantidade(0);return ModelMapper.peca(repo.save(p));
 }
 @Transactional public MovimentacaoView movimentar(Long id,MovimentacaoInput d){return ModelMapper.movimento(registrar(id,d.tipo(),d.quantidade(),d.observacao(),null));}
 @Transactional public MovimentacaoEstoque registrar(Long id,TipoMovimentacao tipo,int quantidade,String obs,Servico servico){
  var p=repo.bloquear(id).orElseThrow(()->new NaoEncontradoException("Peça"));
  if(quantidade<=0)throw new RegraNegocioException("Quantidade deve ser positiva.");
  if(tipo==TipoMovimentacao.SAIDA && p.getQuantidade()<quantidade)throw new RegraNegocioException("Estoque insuficiente.");
  long saldo=(long)p.getQuantidade()+(tipo==TipoMovimentacao.ENTRADA?quantidade:-quantidade);
  if(saldo>Integer.MAX_VALUE)throw new RegraNegocioException("Limite de estoque excedido.");p.setQuantidade((int)saldo);
  var m=new MovimentacaoEstoque();m.setPeca(p);m.setServico(servico);m.setUsuario(acesso.atual());m.setTipo(tipo);m.setQuantidade(quantidade);m.setObservacao(obs);m.setDataHora(LocalDateTime.now());return movimentos.save(m);
 }
 public Page<MovimentacaoView> historico(Long pecaId,Pageable p){return (pecaId==null?movimentos.findAll(p):movimentos.findByPecaId(pecaId,p)).map(ModelMapper::movimento);}

}
