package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="movimentacoes_estoque")
public class MovimentacaoEstoque {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public MovimentacaoEstoque() {}
 public Long getId() {return id;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="peca_id",nullable=false)
 private Peca peca;
 public Peca getPeca() {return peca;}
 public void setPeca(Peca value) {this.peca=value;}
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="servico_id")
 private Servico servico;
 public Servico getServico() {return servico;}
 public void setServico(Servico value) {this.servico=value;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false)
 private Usuario usuario;
 public Usuario getUsuario() {return usuario;}
 public void setUsuario(Usuario value) {this.usuario=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
 private TipoMovimentacao tipo;
 public TipoMovimentacao getTipo() {return tipo;}
 public void setTipo(TipoMovimentacao value) {this.tipo=value;}
 @Column(nullable=false)
 private Integer quantidade;
 public Integer getQuantidade() {return quantidade;}
 public void setQuantidade(Integer value) {this.quantidade=value;}
 @Column(length=1000)
 private String observacao;
 public String getObservacao() {return observacao;}
 public void setObservacao(String value) {this.observacao=value;}
 @Column(nullable=false)
 private LocalDateTime dataHora;
 public LocalDateTime getDataHora() {return dataHora;}
 public void setDataHora(LocalDateTime value) {this.dataHora=value;}
}
