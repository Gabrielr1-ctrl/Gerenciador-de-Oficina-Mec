package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="pecas")
public class Peca {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Peca() {}
 public Long getId() {return id;}
 @Column(nullable=false,unique=true,length=50)
 private String codigo;
 public String getCodigo() {return codigo;}
 public void setCodigo(String value) {this.codigo=value;}
 @Column(nullable=false,length=150)
 private String descricao;
 public String getDescricao() {return descricao;}
 public void setDescricao(String value) {this.descricao=value;}
 @Column(nullable=false,length=60)
 private String categoria;
 public String getCategoria() {return categoria;}
 public void setCategoria(String value) {this.categoria=value;}
 @Column(nullable=false)
 private Integer quantidade;
 public Integer getQuantidade() {return quantidade;}
 public void setQuantidade(Integer value) {this.quantidade=value;}
 @Column(nullable=false)
 private Integer estoqueMinimo;
 public Integer getEstoqueMinimo() {return estoqueMinimo;}
 public void setEstoqueMinimo(Integer value) {this.estoqueMinimo=value;}
 @Column(nullable=false,precision=12,scale=2)
 private BigDecimal precoUnitario;
 public BigDecimal getPrecoUnitario() {return precoUnitario;}
 public void setPrecoUnitario(BigDecimal value) {this.precoUnitario=value;}
}
