package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="veiculos")
public class Veiculo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Veiculo() {}
 public Long getId() {return id;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="cliente_id",nullable=false)
 private Cliente cliente;
 public Cliente getCliente() {return cliente;}
 public void setCliente(Cliente value) {this.cliente=value;}
 @Column(nullable=false, length=60)
 private String marca;
 public String getMarca() {return marca;}
 public void setMarca(String value) {this.marca=value;}
 @Column(nullable=false, length=100)
 private String modelo;
 public String getModelo() {return modelo;}
 public void setModelo(String value) {this.modelo=value;}
 @Column(nullable=false, unique=true, length=7)
 private String placa;
 public String getPlaca() {return placa;}
 public void setPlaca(String value) {this.placa=value;}
 @Column(nullable=false)
 private Integer ano;
 public Integer getAno() {return ano;}
 public void setAno(Integer value) {this.ano=value;}
 @Column(length=1000)
 private String obs;
 public String getObs() {return obs;}
 public void setObs(String value) {this.obs=value;}
}
