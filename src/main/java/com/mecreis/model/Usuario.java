package com.mecreis.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.mecreis.model.enums.*;
@Entity @Table(name="usuarios")
public class Usuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long versao;
 public Usuario() {}
 public Long getId() {return id;}
 @Column(nullable=false, length=150)
 private String nome;
 public String getNome() {return nome;}
 public void setNome(String value) {this.nome=value;}
 @Column(nullable=false, unique=true, length=150)
 private String email;
 public String getEmail() {return email;}
 public void setEmail(String value) {this.email=value;}
 @Column(nullable=false, length=100)
 private String senha;
 public String getSenha() {return senha;}
 public void setSenha(String value) {this.senha=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
 private Perfil perfil;
 public Perfil getPerfil() {return perfil;}
 public void setPerfil(Perfil value) {this.perfil=value;}
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="cliente_id")
 private Cliente cliente;
 public Cliente getCliente() {return cliente;}
 public void setCliente(Cliente value) {this.cliente=value;}
}
