'use strict';
// Shared API client. Credentials are held by the server session, never in Web Storage.
window.MecReis = (() => {
  let token;
  const $ = id => document.getElementById(id);
  const escape = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const money = n => new Intl.NumberFormat('pt-BR', {style:'currency',currency:'BRL'}).format(n ?? 0);
  const date = s => s ? new Date(s).toLocaleString('pt-BR', {dateStyle:'short',timeStyle:'short'}) : '—';
  const labels = {SOLICITADO:'Solicitado',CONFIRMADO:'Confirmado',CONVERTIDO:'Convertido em OS',CANCELADO:'Cancelado',AGENDADO:'Agendado',EM_ANDAMENTO:'Em andamento',CONCLUIDO:'Concluído',ENTRADA:'Entrada',SAIDA:'Saída'};
  const badge = s => `<span class="badge badge-${['CONCLUIDO','CONFIRMADO','ENTRADA'].includes(s)?'success':s==='CANCELADO'||s==='SAIDA'?'danger':s==='EM_ANDAMENTO'||s==='CONVERTIDO'?'info':'warning'}">${escape(labels[s]||s)}</span>`;
  async function csrf() {
    const r = await fetch('/api/auth/csrf', {credentials:'same-origin'});
    if (!r.ok) throw new Error('Não foi possível iniciar uma conexão segura. Atualize a página.');
    token = await r.json();
  }
  async function api(path, method='GET', body) {
    const mutating = !['GET','HEAD'].includes(method);
    if (mutating && !token) await csrf();
    const headers = {Accept:'application/json'};
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (mutating) headers[token.headerName] = token.token;
    let response;
    try {response = await fetch('/api'+path, {method,headers,credentials:'same-origin',...(body===undefined?{}:{body:JSON.stringify(body)})});}
    catch {throw new Error('Sem conexão com o servidor. Verifique se o MecReis está em execução.');}
    const data = response.status===204 ? null : await response.json().catch(()=>null);
    if (!response.ok) {
      if (response.status===401 && path!=='/auth/login' && !location.pathname.endsWith('/index.html') && location.pathname!=='/') location.replace('/index.html');
      const fields = Object.entries(data?.campos||{}).map(([key,value])=>`${key}: ${value}`).join('\n');
      const error = new Error((data?.mensagem || `Falha na operação (${response.status}).`)+(fields?'\n'+fields:''));
      error.status=response.status;throw error;
    }
    return data;
  }
  async function all(path) {
    const out=[];let page=0;
    for (;;) {
      const data=await api(`${path}${path.includes('?')?'&':'?'}page=${page}&size=100&sort=id,asc`);
      out.push(...data.content);
      if (++page >= data.page.totalPages) return out;
    }
  }
  function error(err) {
    const dialog=document.querySelector('dialog[open]');
    let el=dialog?.querySelector('.modal-error');
    if(dialog && !el){el=document.createElement('div');el.className='notice error modal-error';el.setAttribute('role','alert');dialog.prepend(el);}
    el ||= $('page-error');
    if(el){el.textContent=err.message||String(err);el.hidden=false;el.scrollIntoView({block:'nearest'});}
  }
  function clearError(){document.querySelectorAll('.modal-error,#page-error').forEach(el=>{el.hidden=true;el.textContent='';});}
  function success(message){const el=document.createElement('div');el.className='notice success';el.textContent=message;$('notifications')?.append(el);setTimeout(()=>el.remove(),5000);}
  async function run(fn){clearError();try{return await fn();}catch(err){error(err);return null;}}
  function form(id, fn){$(id).addEventListener('submit', e=>{e.preventDefault();const el=e.currentTarget;const btn=el.querySelector('[type=submit]');if(btn.disabled)return;btn.disabled=true;run(()=>fn(el)).finally(()=>btn.disabled=false);});}
  function open(id){clearError();$(id).showModal();}
  function close(id){$(id).close();}
  function options(id,items,label,placeholder='Selecione...'){$(id).innerHTML=`<option value="">${escape(placeholder)}</option>`+items.map(x=>`<option value="${x.id}">${escape(label(x))}</option>`).join('');}
  function empty(id,cols,message='Nenhum registro encontrado.'){$(id).innerHTML=`<tr><td colspan="${cols}" class="empty">${escape(message)}</td></tr>`;}
  function buttons(id,action,label,style='outline'){return `<button class="btn btn-${style} btn-sm" type="button" data-action="${action}" data-id="${id}">${escape(label)}</button>`;}
  function delegate(id,fn){$(id).addEventListener('click',e=>{const b=e.target.closest('[data-action]');if(!b||b.disabled)return;b.disabled=true;run(()=>fn(b.dataset.action,Number(b.dataset.id),b)).finally(()=>b.disabled=false);});}
  function filter(id,fn){let timer;$(id).addEventListener('input',()=>{clearTimeout(timer);timer=setTimeout(()=>run(fn),250);});}
  // Render a locally paginated result list. All API pages are fetched so no records are silently omitted.
  function rows(id,items,cols,render){
    const tbody=$(id);let pager=tbody.closest('.table-container').nextElementSibling;
    if(!pager?.classList.contains('pager')){pager=document.createElement('div');pager.className='pager';tbody.closest('.table-container').after(pager);}
    let page=0;const size=15;
    function draw(){const count=Math.ceil(items.length/size);tbody.innerHTML=items.slice(page*size,(page+1)*size).map(render).join('');if(!items.length)empty(id,cols);
      pager.replaceChildren();pager.hidden=count<=1;if(count<=1)return;
      const prev=document.createElement('button'),next=document.createElement('button'),label=document.createElement('span');
      prev.textContent='Anterior';next.textContent='Próxima';prev.className=next.className='btn btn-outline btn-sm';prev.disabled=page===0;next.disabled=page===count-1;label.textContent=`Página ${page+1} de ${count}`;
      prev.onclick=()=>{page--;draw();};next.onclick=()=>{page++;draw();};pager.append(prev,label,next);
    }draw();
  }
  async function init(){
    document.querySelectorAll('[data-close]').forEach(b=>b.onclick=()=>b.closest('dialog').close());
    const login=location.pathname==='/'||location.pathname.endsWith('/index.html');
    if(login)return null;
    const user=await api('/auth/me');
    const customerPage=location.pathname.endsWith('/cliente-servicos.html');
    if(user.perfil==='CLIENTE'&&!customerPage){location.replace('/pages/cliente-servicos.html');return null;}
    if(user.perfil!=='CLIENTE'&&customerPage){location.replace('/pages/dashboard.html');return null;}
    document.querySelectorAll('[data-admin]').forEach(el=>el.hidden=user.perfil!=='ADMIN');
    document.querySelectorAll('[data-user]').forEach(el=>el.textContent=user.nome);
    document.querySelectorAll('[data-logout]').forEach(el=>el.addEventListener('click',e=>{e.preventDefault();run(async()=>{await api('/auth/logout','POST');token=null;location.replace('/index.html');});}));
    return user;
  }
  return {$,escape,money,date,badge,api,all,csrf,error,success,run,form,open,close,options,empty,buttons,delegate,filter,rows,init};
})();
window.MecReis.ready=window.MecReis.init().catch(err=>{window.MecReis.error(err);return null;});
