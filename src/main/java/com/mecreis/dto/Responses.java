package com.mecreis.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.mecreis.model.enums.*;
public final class Responses {
 private Responses() {}
 public record ClienteView(Long id,String nome,String telefone) {}
 public record UsuarioView(Long id,String nome,String email,Perfil perfil,Long clienteId) {}
 public record VeiculoView(Long id,Long clienteId,String clienteNome,String marca,String modelo,String placa,Integer ano,String obs) {}
 public record AgendamentoView(Long id,Long veiculoId,Long clienteId,String clienteNome,String veiculo,String placa,LocalDateTime dataHora,String descricao,StatusAgendamento status) {}
 public record ItemView(Long id,Long pecaId,String descricao,Integer quantidade,BigDecimal precoUnitario,BigDecimal subtotal) {}
 public record ServicoView(Long id,Long veiculoId,String placa,String veiculo,Long clienteId,String clienteNome,
  Long mecanicoId,String mecanico,Long agendamentoId,String descricao,LocalDateTime dataHora,StatusServico status,
  BigDecimal valorMaoObra,BigDecimal valorPecas,BigDecimal valorTotal,LocalDateTime concluidoEm,List<ItemView> itens) {}
 public record PecaView(Long id,String codigo,String descricao,String categoria,Integer quantidade,Integer estoqueMinimo,BigDecimal precoUnitario,boolean estoqueBaixo) {}
 public record MovimentacaoView(Long id,Long pecaId,Long servicoId,Long usuarioId,TipoMovimentacao tipo,Integer quantidade,String observacao,LocalDateTime dataHora) {}
 public record DashboardView(long agendamentosHoje,long servicosEmAndamento,long servicosConcluidosMes,long pecasEstoqueBaixo,List<AgendamentoView> proximosAgendamentos) {}
}
