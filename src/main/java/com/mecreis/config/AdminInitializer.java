package com.mecreis.config;
import com.mecreis.model.Usuario;
import com.mecreis.model.enums.Perfil;
import com.mecreis.repository.UsuarioRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AdminInitializer {
 @Bean ApplicationRunner criarAdministrador(UsuarioRepository repo,PasswordEncoder encoder,
  @Value("${app.admin.email}") String email,@Value("${app.admin.senha}") String senha){return args->{
   if(email.isBlank() || senha.isBlank()) {
    if(repo.count()==0) throw new IllegalStateException("Primeiro acesso: configure ADMIN_EMAIL e ADMIN_SENHA (mínimo 12 caracteres).");
    return;
   }
   if(repo.existsByEmailIgnoreCase(email)) return;
   if(senha.length()<12 || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
    throw new IllegalStateException("ADMIN_SENHA deve ter pelo menos 12 caracteres e até 72 bytes UTF-8.");
   if(!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalStateException("ADMIN_EMAIL inválido.");
   var u=new Usuario();u.setNome("Administrador");u.setEmail(email.strip().toLowerCase(java.util.Locale.ROOT));
   u.setSenha(encoder.encode(senha));u.setPerfil(Perfil.ADMIN);repo.save(u);
  };}
}
