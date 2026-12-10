'use strict';
(() => {
  const M=MecReis,{$,api,run,form}=M;
  const redirect=user=>location.replace(user.perfil==='CLIENTE'?'/pages/cliente-servicos.html':'/pages/dashboard.html');
  // A failed probe is expected when no session exists; it does not print a login error.
  api('/auth/me').then(redirect).catch(()=>{});
  form('login-form',async()=>{
    try{const user=await api('/auth/login','POST',{email:$('email').value.trim(),senha:$('senha').value});$('senha').value='';redirect(user);}
    catch(err){$('senha').value='';throw err;}
  });
})();
