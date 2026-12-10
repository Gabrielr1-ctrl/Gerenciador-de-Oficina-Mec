package com.mecreis.config;
import com.mecreis.repository.UsuarioRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.*;
import org.springframework.web.cors.*;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService userDetailsService(UsuarioRepository repo){return email->repo.findByEmailIgnoreCase(email)
  .map(u->User.withUsername(u.getEmail()).password(u.getSenha()).roles(u.getPerfil().name()).build())
  .orElseThrow(()->new UsernameNotFoundException("Credenciais inválidas"));}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
  return configuration.getAuthenticationManager();
 }
 @Bean SecurityContextRepository securityContextRepository(){return new HttpSessionSecurityContextRepository();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository contexts) throws Exception {
  return http.cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
   .securityContext(s->s.securityContextRepository(contexts))
   .csrf(c->c.ignoringRequestMatchers(request -> {
     String auth=request.getHeader("Authorization");
     return auth!=null && auth.startsWith("Basic ") && !"cross-site".equals(request.getHeader("Sec-Fetch-Site"));
   }))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/csrf","/api/auth/login").permitAll()
    .requestMatchers("/api/**").authenticated()
    .requestMatchers("/","/index.html","/css/**","/js/**","/pages/**","/favicon.ico","/error").permitAll()
    .anyRequest().denyAll())
   .logout(l->l.logoutUrl("/api/auth/logout").invalidateHttpSession(true).clearAuthentication(true)
    .deleteCookies("JSESSIONID").logoutSuccessHandler((req,res,auth)->res.setStatus(204)))
   .httpBasic(b->b.authenticationEntryPoint((req,res,e)->{res.setStatus(401);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"status\":401,\"mensagem\":\"E-mail ou senha inválidos, ou sessão expirada.\"}");}))
   .exceptionHandling(e->e.accessDeniedHandler((req,res,ex)->{res.setStatus(403);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"status\":403,\"mensagem\":\"Acesso não permitido ou token de segurança expirado. Atualize a página.\"}");}))
   .build();
 }
 @Bean CorsConfigurationSource cors(@Value("${app.cors-origins}") List<String> origins){
  var c=new CorsConfiguration();c.setAllowedOrigins(origins);c.setAllowCredentials(true);
  c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
  c.setAllowedHeaders(List.of("Authorization","Content-Type","X-CSRF-TOKEN"));c.setExposedHeaders(List.of("Location"));
  var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/api/**",c);return source;
 }
}
