'use strict';
MecReis.ready.then(user=>{
 if(!user)return;
 const M=MecReis,{$,api,all,escape:e,buttons:b}=M,customer=user.perfil==='CLIENTE';
 let veiculos=[],agendamentos=[],servicos=[],osId=null,conversaoId=null;
 async function load(){
  const filter=customer?'':$('status-filter').value;
  [agendamentos,servicos]=await Promise.all([all('/agendamentos'),all('/servicos'+(filter?'?status='+filter:''))]);
  agendamentos.sort((a,b)=>a.dataHora.localeCompare(b.dataHora));
  M.rows('agendamentos-list',agendamentos,5,a=>{
   const active=['SOLICITADO','CONFIRMADO'].includes(a.status);
   const actions=(a.status==='SOLICITADO'&&!customer?b(a.id,'confirmar','Confirmar','success'):'')+(a.status==='CONFIRMADO'&&!customer?b(a.id,'converter','Gerar OS','primary'):'')+(active?b(a.id,'cancelar-agenda','Cancelar','danger'):'');
   return `<tr><td>${customer?'':e(a.clienteNome)+'<br>'}${e(a.veiculo)}<span class="hint">${e(a.placa)}</span></td><td>${M.date(a.dataHora)}</td><td class="pre-wrap">${e(a.descricao)}</td><td>${M.badge(a.status)}</td><td><div class="actions">${actions||'—'}</div></td></tr>`;
  });
  M.rows('servicos-list',servicos.reverse(),customer?6:7,s=>`<tr><td>#${s.id}</td><td>${customer?'':e(s.clienteNome)+'<br>'}${e(s.veiculo)}<span class="hint">${e(s.placa)}</span></td>${customer?'':`<td>${e(s.mecanico||'Não atribuído')}</td>`}<td>${M.date(s.dataHora)}</td><td>${M.money(s.valorTotal)}</td><td>${M.badge(s.status)}</td><td>${b(s.id,'ver','Ver')}</td></tr>`);
 }
 async function vehicles(){veiculos=await all('/veiculos');M.options('veiculoId',veiculos,v=>`${v.placa} — ${v.marca} ${v.modelo}${customer?'':' — '+v.clienteNome}`);}
 function localNow(){const d=new Date();return new Date(d.getTime()-d.getTimezoneOffset()*60000).toISOString().slice(0,16);}
 $('agenda-open').onclick=()=>M.run(async()=>{await vehicles();$('agendamento-form').reset();$('dataHora').min=localNow();if(!veiculos.length)throw new Error('Nenhum veículo cadastrado. '+(customer?'Solicite o cadastro à oficina.':'Cadastre um veículo primeiro.'));M.open('agendamento-modal');});
 M.form('agendamento-form',async form=>{await api('/agendamentos','POST',{veiculoId:Number($('veiculoId').value),dataHora:$('dataHora').value,descricao:$('descricao').value.trim()});M.close('agendamento-modal');form.reset();M.success(customer?'Solicitação enviada à oficina.':'Agendamento cadastrado.');await load();});
 async function prepareOs(s=null,a=null){
  await vehicles();const mecanicos=await all('/usuarios/mecanicos');
  M.options('osVeiculo',veiculos,v=>`${v.placa} — ${v.marca} ${v.modelo} — ${v.clienteNome}`);
  M.options('mecanicoId',mecanicos,m=>m.nome,'Sem mecânico atribuído');$('mecanicoId').required=false;
  $('os-form').reset();osId=s?.id??null;conversaoId=a?.id??null;
  const v=s||a;$('osVeiculo').value=v?.veiculoId??'';$('osVeiculo').disabled=Boolean(v);
  $('mecanicoId').value=s?.mecanicoId??'';$('osData').value=v?.dataHora?.slice(0,16)||localNow();$('osDescricao').value=v?.descricao||'';$('valorMaoObra').value=s?.valorMaoObra??0;
  for(const id of ['osData','osDescricao'])$(id).closest('.form-group').hidden=Boolean(a);
  if(!veiculos.length)throw new Error('Cadastre um veículo primeiro.');
  M.open('os-modal');
 }
 if(!customer){
  $('status-filter').onchange=()=>M.run(load);
  $('os-open').onclick=()=>M.run(()=>prepareOs());
  M.form('os-form',async()=>{
   const mecanicoId=$('mecanicoId').value?Number($('mecanicoId').value):null;
   const valorMaoObra=Number($('valorMaoObra').value);
   if(conversaoId)await api('/agendamentos/'+conversaoId+'/servico','POST',{mecanicoId,valorMaoObra});
   else await api('/servicos'+(osId?'/'+osId:''),osId?'PUT':'POST',{veiculoId:Number($('osVeiculo').value),mecanicoId,valorMaoObra,dataHora:$('osData').value,descricao:$('osDescricao').value.trim()});
   M.close('os-modal');M.success(conversaoId?'Agendamento convertido em ordem de serviço.':osId?'Ordem atualizada.':'Ordem de serviço criada.');await load();
  });
 }
 M.delegate('agendamentos-list',async(action,id)=>{
  if(action==='converter'){await prepareOs(null,agendamentos.find(a=>a.id===id));return;}
  const status=action==='confirmar'?'CONFIRMADO':'CANCELADO';
  if(status==='CANCELADO'&&!confirm('Cancelar este agendamento?'))return;
  await api('/agendamentos/'+id+'/status','PATCH',{status});M.success(status==='CONFIRMADO'?'Agendamento confirmado.':'Agendamento cancelado.');await load();
 });
 async function detalhe(id){
  const s=await api('/servicos/'+id);const editable=!customer&&!['CONCLUIDO','CANCELADO'].includes(s.status);
  let controls='';
  if(editable)controls=`<div class="actions">${b(id,'editar-os','Editar OS')}${s.status==='AGENDADO'?b(id,'iniciar','Iniciar','primary'):b(id,'concluir','Concluir','success')}${b(id,'cancelar-os','Cancelar OS','danger')}</div>`;
  $('os-detalhe').innerHTML=`<div class="detail-grid"><p><strong>OS #${s.id}</strong><br>${e(s.veiculo)} — ${e(s.placa)}</p><p>${M.badge(s.status)}<br>${M.date(s.dataHora)}</p></div><p class="pre-wrap">${e(s.descricao)}</p><p>Mecânico: ${e(s.mecanico||'Não atribuído')}</p><h3>Peças utilizadas</h3><div class="table-container"><table><thead><tr><th>Peça</th><th>Quantidade</th><th>Unitário</th><th>Subtotal</th>${editable?'<th>Ação</th>':''}</tr></thead><tbody>${s.itens.map(i=>`<tr><td>${e(i.descricao)}</td><td>${i.quantidade}</td><td>${M.money(i.precoUnitario)}</td><td>${M.money(i.subtotal)}</td>${editable?`<td><button class="btn btn-outline btn-sm" type="button" data-action="remover-item" data-id="${id}" data-item="${i.id}">Remover</button></td>`:''}</tr>`).join('')||`<tr><td colspan="${editable?5:4}" class="empty">Nenhuma peça registrada.</td></tr>`}</tbody></table></div><p>Mão de obra: ${M.money(s.valorMaoObra)}<br>Peças: ${M.money(s.valorPecas)}</p><p class="total">Total: ${M.money(s.valorTotal)}</p>${s.status==='CANCELADO'?'<p class="hint">OS cancelada. As peças foram devolvidas ao estoque; valores mantidos apenas no histórico.</p>':''}${controls}${editable?'<hr><form id="item-form"><h3>Adicionar peça à OS</h3><div class="form-group"><label for="itemPeca">Peça</label><select id="itemPeca" class="form-control" required></select></div><div class="form-group"><label for="itemQtd">Quantidade</label><input id="itemQtd" class="form-control" type="number" min="1" step="1" value="1" required></div><button class="btn btn-primary" type="submit">Adicionar e baixar estoque</button></form>':''}`;
  if(editable){
   const pecas=await all('/estoque/pecas');M.options('itemPeca',pecas,p=>`${p.codigo} — ${p.descricao} (saldo: ${p.quantidade})`);
   M.form('item-form',async()=>{await api('/servicos/'+id+'/itens','POST',{pecaId:Number($('itemPeca').value),quantidade:Number($('itemQtd').value)});await detalhe(id);await load();M.success('Peça adicionada e estoque atualizado.');});
  }
  if(!$('detalhe-modal').open)M.open('detalhe-modal');
 }
 M.delegate('servicos-list',(_,id)=>detalhe(id));
 M.delegate('os-detalhe',async(action,id,button)=>{
  if(action==='editar-os'){const s=await api('/servicos/'+id);M.close('detalhe-modal');await prepareOs(s);return;}
  if(action==='remover-item'){if(!confirm('Remover este item e devolver as peças ao estoque?'))return;await api(`/servicos/${id}/itens/${button.dataset.item}`,'DELETE');}
  else {if(action==='cancelar-os'&&!confirm('Cancelar a OS e devolver todas as peças ao estoque?'))return;await api('/servicos/'+id+'/status','PATCH',{status:{iniciar:'EM_ANDAMENTO',concluir:'CONCLUIDO','cancelar-os':'CANCELADO'}[action]});}
  await detalhe(id);await load();M.success('Ordem de serviço atualizada.');
 });
 M.run(async()=>{if(customer){await vehicles();$('meus-veiculos').innerHTML=veiculos.map(v=>`<div class="vehicle-card"><strong>${e(v.marca)} ${e(v.modelo)}</strong><br>${e(v.placa)} · ${v.ano}</div>`).join('')||'<p class="hint">Nenhum veículo cadastrado. Entre em contato com a oficina.</p>';}await load();});
});
