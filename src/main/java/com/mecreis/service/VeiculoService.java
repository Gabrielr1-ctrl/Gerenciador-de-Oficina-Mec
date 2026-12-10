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
public class VeiculoService {
 private final VeiculoRepository repo;
 private final ClienteService clientes;
 private final AcessoService acesso; public VeiculoService(VeiculoRepository repo,ClienteService clientes,AcessoService acesso){this.repo=repo;this.clientes=clientes;this.acesso=acesso;}

 public Veiculo buscarEntidade(Long id){return repo.findById(id).orElseThrow(()->new NaoEncontradoException("Veículo"));}
 public VeiculoView buscar(Long id){var v=buscarEntidade(id);acesso.conferir(v);return ModelMapper.veiculo(v);}
 public Page<VeiculoView> listar(Long clienteId,Pageable p){
  if(acesso.cliente())clienteId=acesso.clienteId();
  return (clienteId==null?repo.findAll(p):repo.findByClienteId(clienteId,p)).map(ModelMapper::veiculo);
 }
 @Transactional public VeiculoView salvar(Long id,VeiculoInput d){
  var v=id==null?new Veiculo():buscarEntidade(id);String placa=d.placa().replace("-","").toUpperCase(Locale.ROOT);
  if(!placa.equals(v.getPlaca()) && repo.existsByPlaca(placa))throw new RegraNegocioException("Placa já cadastrada.");
  if(d.ano()>Year.now().getValue()+1)throw new RegraNegocioException("Ano não pode superar o próximo ano.");
  // Preserva a titularidade do histórico; transferência requer fluxo próprio.
  if(id!=null && !v.getCliente().getId().equals(d.clienteId()))throw new RegraNegocioException("Proprietário não pode ser alterado neste cadastro.");
  v.setCliente(clientes.buscarEntidade(d.clienteId()));v.setMarca(d.marca().strip());v.setModelo(d.modelo().strip());v.setPlaca(placa);v.setAno(d.ano());v.setObs(d.obs());
  return ModelMapper.veiculo(repo.save(v));
 }
 @Transactional public void excluir(Long id){repo.delete(buscarEntidade(id));repo.flush();}

}
