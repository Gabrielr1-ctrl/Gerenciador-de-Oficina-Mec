'use strict';
MecReis.ready.then(user=>{if(!user)return;const M=MecReis,{$,api,all,escape:e,buttons:b}=M;let clientes=[];
  async function load(){clientes=await all('/clientes?nome='+encodeURIComponent($('busca').value.trim()));M.rows('clientes-list',clientes,3,c=>`<tr><td>${e(c.nome)}</td><td>${e(c.telefone)}</td><td><div class="actions">${b(c.id,'editar','Editar')}${user.perfil==='ADMIN'?b(c.id,'excluir','Excluir','danger'):''}</div></td></tr>`);}
  M.form('cliente-form',async form=>{const id=$('registroId').value;await api('/clientes'+(id?'/'+id:''),id?'PUT':'POST',{nome:$('nome').value.trim(),telefone:$('telefone').value.trim()});form.reset();M.success(id?'Cliente atualizado.':'Cliente cadastrado.');await load();});
  $('cliente-form').addEventListener('reset',()=>{$('registroId').value='';});
  M.delegate('clientes-list',async(action,id)=>{if(action==='editar'){const c=clientes.find(c=>c.id===id);$('registroId').value=id;$('nome').value=c.nome;$('telefone').value=c.telefone;$('nome').focus();}else if(confirm('Excluir este cliente? Cadastros vinculados impedem a exclusão.')){await api('/clientes/'+id,'DELETE');await load();M.success('Cliente excluído.');}});
  M.filter('busca',load);M.run(load);
});
