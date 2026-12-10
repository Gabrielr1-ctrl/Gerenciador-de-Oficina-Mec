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
public class ClienteService {
 private final ClienteRepository repo;
 private final VeiculoRepository veiculos; public ClienteService(ClienteRepository repo,VeiculoRepository veiculos){this.repo=repo;this.veiculos=veiculos;}

 public Cliente buscarEntidade(Long id){return repo.findById(id).orElseThrow(()->new NaoEncontradoException("Cliente"));}
 public ClienteView buscar(Long id){return ModelMapper.cliente(buscarEntidade(id));}
 public Page<ClienteView> listar(String nome,Pageable p){return repo.findByNomeContainingIgnoreCase(nome,p).map(ModelMapper::cliente);}
 @Transactional public ClienteView salvar(Long id,ClienteInput d){var c=id==null?new Cliente():buscarEntidade(id);c.setNome(d.nome().strip());c.setTelefone(d.telefone().strip());return ModelMapper.cliente(repo.save(c));}
 @Transactional public void excluir(Long id){var c=buscarEntidade(id);if(veiculos.existsByClienteId(id))throw new RegraNegocioException("Cliente possui veículos cadastrados.");repo.delete(c);repo.flush();}

}
