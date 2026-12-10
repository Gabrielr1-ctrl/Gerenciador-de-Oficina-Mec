package com.mecreis.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mecreis.model.enums.*;
public final class Requests {
 private Requests() {}
 public record ClienteInput(@NotBlank @Size(max=150) String nome, @NotBlank @Size(max=25) String telefone) {}
 public record VeiculoInput(@NotNull @Positive Long clienteId, @NotBlank @Size(max=60) String marca,
  @NotBlank @Size(max=100) String modelo, @NotBlank @Pattern(regexp="(?i)[A-Z]{3}-?[0-9][A-Z0-9][0-9]{2}") String placa,
  @NotNull @Min(1900) @Max(2100) Integer ano, @Size(max=1000) String obs) {}
 public record UsuarioInput(@NotBlank @Size(max=150) String nome, @NotBlank @Email @Size(max=150) String email,
  @NotBlank @Size(min=12,max=64) String senha, @NotNull Perfil perfil, @Positive Long clienteId) {}
 public record AgendamentoInput(@NotNull @Positive Long veiculoId, @NotNull @Future LocalDateTime dataHora,
  @NotBlank @Size(max=2000) String descricao) {}
 public record AgendamentoStatus(@NotNull StatusAgendamento status) {}
 public record ServicoInput(@NotNull @Positive Long veiculoId, @Positive Long mecanicoId,
  @NotBlank @Size(max=2000) String descricao, @NotNull LocalDateTime dataHora,
  @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal valorMaoObra) {}
 public record ServicoStatus(@NotNull StatusServico status) {}
 public record ConversaoInput(@Positive Long mecanicoId, @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal valorMaoObra) {}
 public record PecaInput(@NotBlank @Size(max=50) String codigo, @NotBlank @Size(max=150) String descricao,
  @NotBlank @Size(max=60) String categoria, @NotNull @Min(0) Integer estoqueMinimo,
  @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal precoUnitario) {}
 public record MovimentacaoInput(@NotNull TipoMovimentacao tipo, @NotNull @Positive Integer quantidade, @Size(max=1000) String observacao) {}
 public record ItemInput(@NotNull @Positive Long pecaId, @NotNull @Positive Integer quantidade) {}
}
