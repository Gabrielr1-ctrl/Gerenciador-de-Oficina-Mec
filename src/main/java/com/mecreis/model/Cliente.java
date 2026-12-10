package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="clientes")
public class Cliente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Cliente() {}
 public Long getId() {return id;}
 @Column(nullable=false, length=150)
 private String nome;
 public String getNome() {return nome;}
 public void setNome(String value) {this.nome=value;}
 @Column(nullable=false, length=25)
 private String telefone;
 public String getTelefone() {return telefone;}
 public void setTelefone(String value) {this.telefone=value;}
}
