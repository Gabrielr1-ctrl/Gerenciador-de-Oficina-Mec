# Teste da interface com API real

O teste executa os HTML e JavaScript reais em jsdom e realiza requisições HTTP contra o Spring Boot. Ele verifica formulários, DOM, sessão, autorização e resultados gravados no banco. Não valida aparência, dimensões, foco ou comportamento visual nativo de um navegador; as operações de `dialog` e navegação são simuladas pelo ambiente DOM.

Use **um banco de teste vazio e isolado**, pois o teste cria registros reais. Não use o banco da oficina. São necessários Node 20+ e npm somente para esse teste, não para utilizar o MecReis.

Inicie a aplicação em outro terminal com um banco H2 apenas em memória:

```bash
export ADMIN_EMAIL='admin@e2e.local'
export ADMIN_SENHA='AdminE2eTeste123!'
mvn spring-boot:run -Dspring-boot.run.arguments='--server.port=18080 --spring.datasource.url=jdbc:h2:mem:e2e;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1'
```

Neste diretório:

```bash
npm install
E2E_EMAIL='admin@e2e.local' E2E_SENHA='AdminE2eTeste123!' npm test
```

`E2E_BASE` permite trocar a URL padrão `http://localhost:18080`. Reinicie a aplicação com um banco vazio antes de repetir a suíte, pois placa, código de peça e e-mail do cliente são fixos de teste.
