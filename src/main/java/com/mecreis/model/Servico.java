package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="servicos")
public class Servico {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Servico() {}
 public Long getId() {return id;}
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="veiculo_id",nullable=false)
 private Veiculo veiculo;
 public Veiculo getVeiculo() {return veiculo;}
 public void setVeiculo(Veiculo value) {this.veiculo=value;}
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="mecanico_id")
 private Usuario mecanico;
 public Usuario getMecanico() {return mecanico;}
 public void setMecanico(Usuario value) {this.mecanico=value;}
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="agendamento_id",unique=true)
 private Agendamento agendamento;
 public Agendamento getAgendamento() {return agendamento;}
 public void setAgendamento(Agendamento value) {this.agendamento=value;}
 @Column(nullable=false,length=2000)
 private String descricao;
 public String getDescricao() {return descricao;}
 public void setDescricao(String value) {this.descricao=value;}
 @Column(nullable=false)
 private LocalDateTime dataHora;
 public LocalDateTime getDataHora() {return dataHora;}
 public void setDataHora(LocalDateTime value) {this.dataHora=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
 private StatusServico status;
 public StatusServico getStatus() {return status;}
 public void setStatus(StatusServico value) {this.status=value;}
 @Column(nullable=false,precision=12,scale=2)
 private BigDecimal valorMaoObra;
 public BigDecimal getValorMaoObra() {return valorMaoObra;}
 public void setValorMaoObra(BigDecimal value) {this.valorMaoObra=value;}
 
 private LocalDateTime concluidoEm;
 public LocalDateTime getConcluidoEm() {return concluidoEm;}
 public void setConcluidoEm(LocalDateTime value) {this.concluidoEm=value;}
}
