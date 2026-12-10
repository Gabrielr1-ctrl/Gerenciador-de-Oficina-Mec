package com.mecreis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class SessionIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper json;
 private String token(MockHttpSession session)throws Exception {
  var response=mvc.perform(get("/api/auth/csrf").session(session)).andExpect(status().isOk()).andReturn().getResponse();
  return json.readTree(response.getContentAsString()).get("token").asText();
 }
 private MockHttpSession login()throws Exception {
  var session=new MockHttpSession();String before=session.getId();String token=token(session);
  var response=mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN",token)
   .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"admin@teste.local\",\"senha\":\"AdminTeste123!\"}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("ADMIN")).andReturn();
  assertThat(session.getId()).isNotEqualTo(before);
  assertThat(json.readTree(response.getResponse().getContentAsString()).has("senha")).isFalse();
  return session;
 }
 @Test void loginPermaneceEntrePaginasERequisicoes()throws Exception {
  var session=login();
  mvc.perform(get("/pages/dashboard.html").session(session)).andExpect(status().isOk());
  mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
  mvc.perform(get("/pages/clientes.html").session(session)).andExpect(status().isOk());
  mvc.perform(get("/api/clientes").session(session)).andExpect(status().isOk());
 }
 @Test void mutacoesDaSessaoExigemCsrf()throws Exception {
  var session=login();
  var request="{\"nome\":\"Cliente da sessão\",\"telefone\":\"35999999999\"}";
  mvc.perform(post("/api/clientes").session(session).contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isForbidden());
  mvc.perform(post("/api/clientes").session(session).header("X-CSRF-TOKEN",token(session))
   .contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated());
 }
 @Test void logoutInvalidaSessao()throws Exception {
  var session=login();
  mvc.perform(post("/api/auth/logout").session(session).header("X-CSRF-TOKEN",token(session))).andExpect(status().isNoContent());
  assertThat(session.isInvalid()).isTrue();
  mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
 }
 @Test void loginRejeitaSenhaIncorretaEFormularioSemToken()throws Exception {
  var session=new MockHttpSession();String data="{\"email\":\"admin@teste.local\",\"senha\":\"senha-incorreta\"}";
  mvc.perform(post("/api/auth/login").session(session).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isForbidden());
  mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN",token(session)).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isUnauthorized());
 }
 @Test void entregaHtmlCssEJavascript()throws Exception {
  for(String path:new String[]{"/index.html","/pages/dashboard.html","/pages/clientes.html","/pages/veiculos.html","/pages/servicos.html","/pages/estoque.html","/pages/cliente-servicos.html","/css/global.css","/js/main.js","/js/servicos.js"})
   mvc.perform(get(path)).andExpect(status().isOk());
 }
}
