package com.mecreis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.http.MediaType;
import java.util.*;
import java.util.concurrent.*;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class ApiIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper json;
 static final String ADMIN="admin@teste.local", SENHA="AdminTeste123!";
 static final java.util.concurrent.atomic.AtomicInteger PLACAS=new java.util.concurrent.atomic.AtomicInteger(1000);
 String sufixo(){return UUID.randomUUID().toString().substring(0,8);}
 JsonNode chamar(MockHttpServletRequestBuilder req,Object body,int status,String usuario) throws Exception {
  if(usuario!=null)req.with(httpBasic(usuario,SENHA));
  if(body!=null)req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
  var res=mvc.perform(req).andReturn().getResponse();
  assertThat(res.getStatus()).as(res.getContentAsString()).isEqualTo(status);
  return res.getContentAsByteArray().length==0?json.nullNode():json.readTree(res.getContentAsByteArray());
 }
 JsonNode admin(MockHttpServletRequestBuilder req,Object body,int status)throws Exception{return chamar(req,body,status,ADMIN);}
 long cliente() throws Exception {return admin(post("/api/clientes"),Map.of("nome","Cliente "+sufixo(),"telefone","35999999999"),201).get("id").asLong();}
 long veiculo(long cliente) throws Exception {
  // Placas válidas e distintas, sem depender da ordem dos testes.
  var n=PLACAS.getAndIncrement();
  return admin(post("/api/veiculos"),Map.of("clienteId",cliente,"marca","Honda","modelo","Civic","placa",String.format("TST%04d",n),"ano",2020),201).get("id").asLong();
 }
 long peca()throws Exception{return admin(post("/api/estoque/pecas"),Map.of("codigo",sufixo(),"descricao","Filtro","categoria","Filtros","estoqueMinimo",2,"precoUnitario",35),201).get("id").asLong();}
 long servico(long v)throws Exception{return admin(post("/api/servicos"),Map.of("veiculoId",v,"descricao","Revisão","dataHora",LocalDateTime.now().toString(),"valorMaoObra",100),201).get("id").asLong();}
 String usuarioCliente(long cliente)throws Exception{
  String email=sufixo()+"@teste.local";
  var u=admin(post("/api/usuarios"),Map.of("nome","Acesso cliente","email",email,"senha",SENHA,"perfil","CLIENTE","clienteId",cliente),201);
  assertThat(u.has("senha")).isFalse();return email;
 }
 @Test void exigeAutenticacao()throws Exception{chamar(get("/api/clientes"),null,401,null);}
 @Test void validaDadosERecursoAusente()throws Exception{
  admin(post("/api/clientes"),Map.of("nome","","telefone",""),400);
  admin(get("/api/clientes/99999999"),null,404);
  admin(post("/api/servicos"),Map.of(),400);
 }
 @Test void cadastroAtualizacaoEPaginacao()throws Exception{
  long id=cliente();admin(put("/api/clientes/"+id),Map.of("nome","Nome atualizado","telefone","12345"),200);
  assertThat(admin(get("/api/clientes/"+id),null,200).get("nome").asText()).isEqualTo("Nome atualizado");
  assertThat(admin(get("/api/clientes?size=1"),null,200).get("content").size()).isEqualTo(1);
 }
 @Test void placaDuplicadaNormalizadaERelacionamentoProtegido()throws Exception{
  long c=cliente(),v=veiculo(c);String placa=admin(get("/api/veiculos/"+v),null,200).get("placa").asText();
  admin(post("/api/veiculos"),Map.of("clienteId",c,"marca","Honda","modelo","Civic","placa",placa,"ano",2020),409);
  admin(delete("/api/clientes/"+c),null,409);
 }
 @Test void clienteAcessaSomenteSeusDados()throws Exception{
  long c=cliente(),v=veiculo(c),outro=veiculo(cliente());String email=usuarioCliente(c);
  chamar(get("/api/veiculos/"+v),null,200,email);
  chamar(get("/api/veiculos/"+outro),null,403,email);
  var lista=chamar(get("/api/veiculos?clienteId=999999"),null,200,email);
  assertThat(lista.get("content").size()).isEqualTo(1);
  chamar(get("/api/estoque/pecas"),null,403,email);
  chamar(get("/api/clientes"),null,403,email);
  chamar(get("/api/usuarios"),null,403,email);
  chamar(post("/api/agendamentos"),Map.of("veiculoId",outro,"dataHora",LocalDateTime.now().plusDays(1).toString(),"descricao","Revisão"),403,email);
 }
 @Test void converteAgendamentoUmaUnicaVez()throws Exception{
  long c=cliente(),v=veiculo(c);String email=usuarioCliente(c);
  long id=chamar(post("/api/agendamentos"),Map.of("veiculoId",v,"dataHora",LocalDateTime.now().plusDays(1).toString(),"descricao","Revisão"),201,email).get("id").asLong();
  admin(post("/api/agendamentos/"+id+"/servico"),Map.of("valorMaoObra",100),409);
  admin(patch("/api/agendamentos/"+id+"/status"),Map.of("status","CONFIRMADO"),200);
  admin(post("/api/agendamentos/"+id+"/servico"),Map.of("valorMaoObra",100),201);
  admin(post("/api/agendamentos/"+id+"/servico"),Map.of("valorMaoObra",100),409);
 }
 @Test void estoqueInsuficienteNaoAlteraSaldo()throws Exception{
  long p=peca();admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","ENTRADA","quantidade",5),201);
  admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","SAIDA","quantidade",6),409);
  assertThat(admin(get("/api/estoque/pecas/"+p),null,200).get("quantidade").asInt()).isEqualTo(5);
  admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","ENTRADA","quantidade",-1),400);
 }
 @Test void consumoTotalECancelamentoEstornamUmaVez()throws Exception{
  long p=peca(),s=servico(veiculo(cliente()));
  admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","ENTRADA","quantidade",5),201);
  var os=admin(post("/api/servicos/"+s+"/itens"),Map.of("pecaId",p,"quantidade",2),200);
  assertThat(os.get("valorTotal").decimalValue()).isEqualByComparingTo("170");
  admin(patch("/api/servicos/"+s+"/status"),Map.of("status","CANCELADO"),200);
  admin(patch("/api/servicos/"+s+"/status"),Map.of("status","CANCELADO"),409);
  assertThat(admin(get("/api/estoque/pecas/"+p),null,200).get("quantidade").asInt()).isEqualTo(5);
 }
 @Test void removerItemDevolveEstoqueEServicoConcluidoNaoEdita()throws Exception{
  long p=peca(),s=servico(veiculo(cliente()));
  admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","ENTRADA","quantidade",5),201);
  var os=admin(post("/api/servicos/"+s+"/itens"),Map.of("pecaId",p,"quantidade",2),200);
  long item=os.get("itens").get(0).get("id").asLong();
  admin(delete("/api/servicos/"+s+"/itens/"+item),null,204);
  assertThat(admin(get("/api/estoque/pecas/"+p),null,200).get("quantidade").asInt()).isEqualTo(5);
  admin(patch("/api/servicos/"+s+"/status"),Map.of("status","CONCLUIDO"),409);
  admin(patch("/api/servicos/"+s+"/status"),Map.of("status","EM_ANDAMENTO"),200);
  admin(patch("/api/servicos/"+s+"/status"),Map.of("status","CONCLUIDO"),200);
  admin(post("/api/servicos/"+s+"/itens"),Map.of("pecaId",p,"quantidade",1),409);
  assertThat(admin(get("/api/dashboard"),null,200).get("servicosConcluidosMes").asInt()).isGreaterThanOrEqualTo(1);
 }
 @Test void consumoSemSaldoNaoCriaItem()throws Exception{
  long p=peca(),s=servico(veiculo(cliente()));
  admin(post("/api/servicos/"+s+"/itens"),Map.of("pecaId",p,"quantidade",1),409);
  assertThat(admin(get("/api/servicos/"+s),null,200).get("itens").size()).isEqualTo(0);
  assertThat(admin(get("/api/estoque/pecas/"+p),null,200).get("quantidade").asInt()).isEqualTo(0);
 }
 @Test void saidasConcorrentesNaoDeixamEstoqueNegativo()throws Exception{
  long p=peca();admin(post("/api/estoque/pecas/"+p+"/movimentacoes"),Map.of("tipo","ENTRADA","quantidade",5),201);
  var pool=Executors.newFixedThreadPool(2);var largada=new CountDownLatch(1);
  Callable<Integer> saida=()->{largada.await();return mvc.perform(post("/api/estoque/pecas/"+p+"/movimentacoes")
   .with(httpBasic(ADMIN,SENHA)).contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"SAIDA\",\"quantidade\":4}")).andReturn().getResponse().getStatus();};
  try{var a=pool.submit(saida);var b=pool.submit(saida);largada.countDown();assertThat(List.of(a.get(20,TimeUnit.SECONDS),b.get(20,TimeUnit.SECONDS))).containsExactlyInAnyOrder(201,409);}
  finally{pool.shutdownNow();}
  assertThat(admin(get("/api/estoque/pecas/"+p),null,200).get("quantidade").asInt()).isEqualTo(1);
 }
}
