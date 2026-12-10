// Run only against a fresh, isolated database with an administrator fixture.
// npm install && E2E_EMAIL=... E2E_SENHA=... npm test
const {JSDOM,CookieJar,VirtualConsole}=require('jsdom');
const assert=require('node:assert/strict');
const base=process.env.E2E_BASE||'http://localhost:18080';
const email=process.env.E2E_EMAIL,senha=process.env.E2E_SENHA;
if(!email||!senha)throw Error('Configure E2E_EMAIL e E2E_SENHA para um administrador em um banco de teste isolado.');
const jar=new CookieJar();let dom;const errors=[];
async function wait(fn,label){const end=Date.now()+10000;while(Date.now()<end){if(fn())return;await new Promise(r=>setTimeout(r,30));}throw Error('Timeout: '+label+' | '+dom?.window.document.querySelector('#page-error')?.textContent+' | '+dom?.window.document.querySelector('.modal-error')?.textContent);}
async function open(path){console.log('Abrindo',path);await new Promise(r=>setTimeout(r,300));if(dom)dom.window.close();const vc=new VirtualConsole();vc.on('jsdomError',err=>{if(!err.message.includes('Not implemented: navigation'))errors.push(err.message);});
 dom=await JSDOM.fromURL(base+path,{cookieJar:jar,resources:'usable',runScripts:'dangerously',virtualConsole:vc,beforeParse(w){
  w.confirm=()=>true;w.HTMLElement.prototype.scrollIntoView=()=>{};
  w.HTMLDialogElement.prototype.showModal=function(){this.setAttribute('open','');};
  w.HTMLDialogElement.prototype.close=function(){this.removeAttribute('open');};
  w.fetch=async(path,options={})=>{const url=new URL(path,w.location.href).href;const headers=new Headers(options.headers);headers.set('Cookie',jar.getCookieStringSync(url));
   const response=await fetch(url,{...options,headers});for(const cookie of response.headers.getSetCookie())jar.setCookieSync(cookie,url);return response;};
 }});await new Promise(resolve=>dom.window.addEventListener('load',resolve,{once:true}));await dom.window.MecReis.ready;
}
const el=id=>dom.window.document.getElementById(id);
function fill(id,value){el(id).value=String(value);}
function click(id){el(id).click();}
async function submit(id){const form=el(id);assert.ok(form.checkValidity(),'Formulário inválido: '+id);form.querySelector('[type=submit]').click();}
const text=id=>el(id).textContent;
async function see(id,value){await wait(()=>text(id).includes(value),id+' contém '+value);}
async function action(id,name){const b=[...el(id).querySelectorAll('button')].find(b=>b.textContent===name);assert.ok(b,'Botão: '+name);b.click();}
async function login(user,password){await open('/index.html');fill('email',user);fill('senha',password);await submit('login-form');await wait(()=>jar.getCookieStringSync(base).includes('JSESSIONID')&&el('senha').value==='','login');await new Promise(r=>setTimeout(r,300));}
(async()=>{
 await login(email,senha);await open('/pages/dashboard.html');await see('hoje','0');
 await open('/pages/clientes.html');fill('nome','Cliente DOM');fill('telefone','35999999999');await submit('cliente-form');await see('clientes-list','Cliente DOM');
 await action('clientes-list','Editar');fill('telefone','35988888888');await submit('cliente-form');await see('clientes-list','35988888888');
 await open('/pages/veiculos.html');await wait(()=>el('clienteId').options.length>1,'clientes carregados');fill('clienteId',el('clienteId').options[1].value);fill('marca','Honda');fill('modelo','Civic');fill('placa','DOM1234');fill('ano',2020);await submit('veiculo-form');await see('veiculos-list','DOM1234');
 await open('/pages/estoque.html');click('peca-open');fill('codigo','DOM-001');fill('descricao','Filtro DOM');fill('categoria','Filtros');fill('precoUnitario',35);await submit('peca-form');await see('pecas-list','Filtro DOM');
 await action('pecas-list','+ Entrada');fill('quantidade',5);await submit('mov-form');await see('pecas-list','5 un.');
 await action('pecas-list','− Saída');fill('quantidade',6);await submit('mov-form');await wait(()=>el('mov-modal').textContent.includes('Estoque insuficiente.'),'erro de saldo exibido');dom.window.MecReis.close('mov-modal');
 await open('/pages/servicos.html');click('os-open');await wait(()=>el('os-modal').open,'modal de OS');fill('osVeiculo',el('osVeiculo').options[1].value);fill('osDescricao','Revisão DOM');fill('valorMaoObra',100);await submit('os-form');await see('servicos-list','Honda Civic');
 await action('servicos-list','Ver');await wait(()=>el('detalhe-modal').open,'detalhes');fill('itemPeca',el('itemPeca').options[1].value);fill('itemQtd',2);await submit('item-form');await see('os-detalhe','170,00');
 await wait(()=>!![...el('os-detalhe').querySelectorAll('button')].find(b=>b.textContent==='Iniciar'&&!b.disabled),'iniciar disponível');await action('os-detalhe','Iniciar');await see('os-detalhe','Em andamento');
 await wait(()=>!![...el('os-detalhe').querySelectorAll('button')].find(b=>b.textContent==='Concluir'&&!b.disabled),'concluir disponível');await action('os-detalhe','Concluir');await see('os-detalhe','Concluído');
 await open('/pages/estoque.html');await see('pecas-list','3 un.');
 await open('/pages/dashboard.html');click('usuarios-open');await wait(()=>el('usuarios-modal').open,'acessos');fill('usuarioNome','Cliente DOM');fill('usuarioEmail','cliente.dom@e2e.local');fill('usuarioSenha','ClienteDOM123!');fill('usuarioClienteId',el('usuarioClienteId').options[1].value);await submit('usuario-form');await wait(()=>!el('usuarios-modal').open,'acesso criado');
 dom.window.document.querySelector('[data-logout]').click();await wait(()=>jar.getCookieStringSync(base)==='','logout limpa cookie');
 await login('cliente.dom@e2e.local','ClienteDOM123!');await open('/pages/cliente-servicos.html');await see('meus-veiculos','DOM1234');await see('servicos-list','Concluído');
 click('agenda-open');await wait(()=>el('agendamento-modal').open,'solicitar agendamento');fill('veiculoId',el('veiculoId').options[1].value);fill('dataHora','2027-02-10T14:00');fill('descricao','Revisão solicitada pelo cliente');await submit('agendamento-form');await see('agendamentos-list','Solicitado');
 await action('agendamentos-list','Cancelar');await see('agendamentos-list','Cancelado');
 // A malicious customer request cannot access inventory even using the same session.
 const forbidden=await dom.window.fetch('/api/estoque/pecas');assert.equal(forbidden.status,403);
 assert.equal(dom.window.localStorage.length,0);assert.equal(dom.window.sessionStorage.length,0);
 assert.deepEqual(errors,[],'Erros de scripts no DOM');
 console.log('PASS: formulários reais + API HTTP. Login, navegação com sessão, clientes (cadastro/edição), veículos, peças, entrada, saldo insuficiente, OS, consumo, total, conclusão, acesso de cliente, logout, histórico, solicitação/cancelamento e autorização.');
 console.log('Sem senhas em Web Storage. Sem erros JavaScript detectados. Teste de DOM com jsdom; não valida renderização visual.');
 dom.window.close();
})().catch(err=>{console.error(err);if(dom)dom.window.close();process.exit(1);});
