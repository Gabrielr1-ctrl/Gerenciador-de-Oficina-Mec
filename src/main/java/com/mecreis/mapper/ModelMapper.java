package com.mecreis.mapper;
import com.mecreis.model.*;
import com.mecreis.dto.Responses.*;
import java.math.BigDecimal;
import java.util.List;
public final class ModelMapper {
 private ModelMapper() {}
 public static ClienteView cliente(Cliente c) {return new ClienteView(c.getId(),c.getNome(),c.getTelefone());}
 public static UsuarioView usuario(Usuario u) {return new UsuarioView(u.getId(),u.getNome(),u.getEmail(),u.getPerfil(),u.getCliente()==null?null:u.getCliente().getId());}
 public static VeiculoView veiculo(Veiculo v) {return new VeiculoView(v.getId(),v.getCliente().getId(),v.getCliente().getNome(),v.getMarca(),v.getModelo(),v.getPlaca(),v.getAno(),v.getObs());}
 public static AgendamentoView agendamento(Agendamento a) {var v=a.getVeiculo();return new AgendamentoView(a.getId(),v.getId(),v.getCliente().getId(),v.getCliente().getNome(),v.getMarca()+" "+v.getModelo(),v.getPlaca(),a.getDataHora(),a.getDescricao(),a.getStatus());}
 public static PecaView peca(Peca p) {return new PecaView(p.getId(),p.getCodigo(),p.getDescricao(),p.getCategoria(),p.getQuantidade(),p.getEstoqueMinimo(),p.getPrecoUnitario(),p.getQuantidade()<=p.getEstoqueMinimo());}
 public static MovimentacaoView movimento(MovimentacaoEstoque m) {return new MovimentacaoView(m.getId(),m.getPeca().getId(),m.getServico()==null?null:m.getServico().getId(),m.getUsuario().getId(),m.getTipo(),m.getQuantidade(),m.getObservacao(),m.getDataHora());}
 public static ItemView item(ItemServico i) {return new ItemView(i.getId(),i.getPeca().getId(),i.getPeca().getDescricao(),i.getQuantidade(),i.getPrecoUnitario(),i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())));}
 public static ServicoView servico(Servico s,List<ItemServico> itens) {
  var v=s.getVeiculo();var m=s.getMecanico();var views=itens.stream().map(ModelMapper::item).toList();
  var pecas=views.stream().map(ItemView::subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
  return new ServicoView(s.getId(),v.getId(),v.getPlaca(),v.getMarca()+" "+v.getModelo(),v.getCliente().getId(),v.getCliente().getNome(),m==null?null:m.getId(),m==null?null:m.getNome(),s.getAgendamento()==null?null:s.getAgendamento().getId(),s.getDescricao(),s.getDataHora(),s.getStatus(),s.getValorMaoObra(),pecas,s.getValorMaoObra().add(pecas),s.getConcluidoEm(),views);
 }
}
