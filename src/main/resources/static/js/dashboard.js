'use strict';
MecReis.ready.then(user=>{if(!user)return;const M=MecReis,{$,api,all,escape:e}=M;
 M.run(async()=>{const d=await api('/dashboard');$('hoje').textContent=d.agendamentosHoje;$('andamento').textContent=d.servicosEmAndamento;$('concluidos').textContent=d.servicosConcluidosMes;$('baixo').textContent=d.pecasEstoqueBaixo;M.rows('agenda-list',d.proximosAgendamentos,5,a=>`<tr><td>${e(a.clienteNome)}</td><td>${e(a.veiculo)}</td><td>${e(a.placa)}</td><td>${M.date(a.dataHora)}</td><td>${M.badge(a.status)}</td></tr>`);});
 if(user.perfil!=='ADMIN')return;
 $('usuarios-open').onclick=()=>M.run(async()=>{const clientes=await all('/clientes');M.options('usuarioClienteId',clientes,c=>c.nome);M.open('usuarios-modal');});
 $('perfil').onchange=()=>{$('usuarioClienteId').required=$('perfil').value==='CLIENTE';$('usuarioClienteId').closest('.form-group').hidden=$('perfil').value!=='CLIENTE';};
 M.form('usuario-form',async form=>{const d={nome:$('usuarioNome').value.trim(),email:$('usuarioEmail').value.trim(),senha:$('usuarioSenha').value,perfil:$('perfil').value};if(d.perfil==='CLIENTE')d.clienteId=Number($('usuarioClienteId').value);await api('/usuarios','POST',d);form.reset();$('perfil').onchange();M.close('usuarios-modal');M.success('Acesso criado. Informe as credenciais ao titular.');});
});
