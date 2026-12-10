package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="itens_servico")
public class ItemServico {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public ItemServico() {}
 public Long getId() {return id;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="servico_id",nullable=false)
 private Servico servico;
 public Servico getServico() {return servico;}
 public void setServico(Servico value) {this.servico=value;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="peca_id",nullable=false)
 private Peca peca;
 public Peca getPeca() {return peca;}
 public void setPeca(Peca value) {this.peca=value;}
 @Column(nullable=false)
 private Integer quantidade;
 public Integer getQuantidade() {return quantidade;}
 public void setQuantidade(Integer value) {this.quantidade=value;}
 @Column(nullable=false,precision=12,scale=2)
 private BigDecimal precoUnitario;
 public BigDecimal getPrecoUnitario() {return precoUnitario;}
 public void setPrecoUnitario(BigDecimal value) {this.precoUnitario=value;}
}
