package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="agendamentos")
public class Agendamento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Agendamento() {}
 public Long getId() {return id;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="veiculo_id",nullable=false)
 private Veiculo veiculo;
 public Veiculo getVeiculo() {return veiculo;}
 public void setVeiculo(Veiculo value) {this.veiculo=value;}
 @Column(nullable=false)
 private LocalDateTime dataHora;
 public LocalDateTime getDataHora() {return dataHora;}
 public void setDataHora(LocalDateTime value) {this.dataHora=value;}
 @Column(nullable=false,length=2000)
 private String descricao;
 public String getDescricao() {return descricao;}
 public void setDescricao(String value) {this.descricao=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
 private StatusAgendamento status;
 public StatusAgendamento getStatus() {return status;}
 public void setStatus(StatusAgendamento value) {this.status=value;}
}
