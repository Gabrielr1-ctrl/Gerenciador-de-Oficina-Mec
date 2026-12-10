# MecReis — front-end e back-end integrados

Java 21, Spring Boot 3.5.7, Spring MVC, Spring Data JPA, Spring Security, Flyway, HTML/CSS/JavaScript. As seis telas fornecidas agora consomem dados reais. Login, CSS global e scripts foram incluídos. Não depende de Node para executar o sistema.

## Iniciar o sistema

Instale JDK 21 completo e Maven 3.9+. Abra `pom.xml` como projeto Maven no IntelliJ ou NetBeans. No primeiro acesso, configure o administrador. Não há senha padrão.

Linux/macOS:

```bash
export ADMIN_EMAIL='admin@mecreis.local'
export ADMIN_SENHA='EscolhaUmaSenhaLocal123!'
export JAVA_TOOL_OPTIONS='-Duser.timezone=America/Sao_Paulo'
mvn spring-boot:run
```

PowerShell:

```powershell
$env:ADMIN_EMAIL='admin@mecreis.local'
$env:ADMIN_SENHA='EscolhaUmaSenhaLocal123!'
$env:JAVA_TOOL_OPTIONS='-Duser.timezone=America/Sao_Paulo'
mvn spring-boot:run
```

Abra **http://localhost:8080** e entre com as credenciais configuradas. O Spring Boot serve o front e a API na mesma origem; não abra os HTML diretamente como `file://` nem use Live Server para esta versão. Não há configuração de URL da API no JavaScript: as chamadas usam `/api` relativo ao servidor.

O perfil padrão `dev` usa H2 persistente em `./data`. A senha do administrador só é gravada quando o e-mail ainda não existe: alterar a variável depois não redefine a senha já gravada.

## Usar MySQL

Crie um banco vazio dedicado:

```sql
CREATE DATABASE mecreis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Configure um usuário de banco específico e exporte `SPRING_PROFILES_ACTIVE=mysql`, `DB_USERNAME`, `DB_PASSWORD` e, se necessário, `DB_URL`. O valor padrão de DB_URL está em `.env.example`. O Spring não lê esse arquivo automaticamente: configure as variáveis na IDE ou no terminal. Flyway cria as tabelas e Hibernate valida o esquema. O usuário precisa das permissões de migração no banco dedicado. Não reutilize tabelas antigas nem use `ddl-auto=create`.

MySQL não foi executado neste ambiente; a execução validada usou H2.

## O que funciona nas telas

| Tela | Integração |
| --- | --- |
| Login | Valida credenciais, mantém sessão entre páginas e direciona por perfil |
| Dashboard | Indicadores reais e próximos agendamentos; administrador pode criar acessos |
| Clientes | Listagem, busca por nome, cadastro, edição e exclusão conforme permissões |
| Veículos | Seleção de proprietário carregada da API; cadastro, listagem e edição; exclusão administrativa |
| Serviços | Solicitações, confirmação/cancelamento, conversão em OS, criação/edição de OS, atribuição de mecânico e mudança de status |
| Detalhe da OS | Peças, quantidades, valores, total, consumo e devolução ao estoque |
| Estoque | Busca, cadastro/edição de peças, entradas/saídas e histórico real |
| Área do cliente | Seus veículos, agendamentos e histórico; solicitação e cancelamento de agendamento |

As listas carregam todas as páginas da API e exibem 15 registros por página na interface. Isso atende uma oficina pequena; para bases muito grandes, recomenda-se paginação remota também na interface. Mensagens de validação, falha de conexão, falta de saldo e permissão são exibidas na tela. Botões de gravação são bloqueados enquanto a requisição está em andamento.

## Login e segurança

O front usa sessão no servidor com cookie `JSESSIONID` HttpOnly e SameSite=Lax, com expiração após 30 minutos sem atividade. Não grava senhas ou tokens de autenticação em localStorage/sessionStorage. O ID da sessão muda ao entrar; o logout invalida a sessão.

Operações do navegador usam token CSRF obtido em `GET /api/auth/csrf`, enviado como `X-CSRF-TOKEN`. Login: `POST /api/auth/login` com `{"email":"...","senha":"..."}`. Logout: `POST /api/auth/logout`. `GET /api/auth/me` informa o usuário atual sem senha/hash. O Basic da API anterior permanece disponível para ferramentas como curl; o front não utiliza Basic. Fora do ambiente local, publique com HTTPS e cookie Secure (`SERVER_SERVLET_SESSION_COOKIE_SECURE=true`).

| Perfil | Acesso |
| --- | --- |
| ADMIN | Todas as telas; criação de acessos; exclusões permitidas quando não há vínculos |
| MECANICO | Operações da oficina; sem gestão de usuários nem exclusão física de clientes/veículos |
| CLIENTE | Apenas seus veículos, agendamentos e serviços; pode solicitar/cancelar seus agendamentos |

As permissões são verificadas no servidor. A proteção visual apenas orienta a navegação. Para criar acesso de cliente: cadastre Cliente e Veículo, abra Dashboard → Gerenciar acessos e vincule o perfil CLIENTE ao cadastro. Para mecânico, crie um acesso MECANICO; ele aparece na seleção de mecânicos das ordens.

Não há autorregistro público, recuperação de senha ou troca de proprietário de veículo nesta versão.

## Arquitetura em camadas e MVC

```text
src/main/java/com/mecreis/
  controller/  Controladores REST do Spring MVC; rotas, entrada e códigos HTTP
  dto/         Records de entrada/saída; não expõem entidades ou hash de senha
  service/     Regras de negócio, transações, autorização por proprietário
  repository/  Interfaces Spring Data JPA; consultas e bloqueios de escrita
  model/       Entidades e relacionamentos JPA
  model/enums/ Perfis, status e tipos de movimentação
  mapper/      Conversão de entidades em DTOs dentro das transações
  exception/   Exceções de negócio e tratamento HTTP centralizado
  config/      Segurança, CORS, paginação e inicialização do administrador
```

No MVC desta API, `model` representa o domínio, `controller` recebe as requisições pelo Spring MVC e os HTML existentes são a View, consumindo respostas JSON. Não há templates Thymeleaf: trata-se de MVC REST com front-end separado. Repositórios não são acessados pelos controllers. Injeção de dependências por construtor, transações nas services e `open-in-view=false`.

Entidades: Cliente, Usuario, Veiculo, Agendamento, Servico, Peca, ItemServico e MovimentacaoEstoque. Um usuário de perfil MECANICO pode ser vinculado à ordem de serviço. Um usuário CLIENTE deve estar vinculado a um Cliente. Não há cadastro público de administradores.

## Rotas

Todas com prefixo `/api`. Listas são paginadas, com `?page=0&size=20&sort=id,asc`; o array está em `content`, e os metadados em `page`. Use nomes de atributos da entidade em `sort`. A lista de movimentações usa ID decrescente por padrão.

| Método | Rota | Função |
| --- | --- | --- |
| GET | /auth/me | Usuário autenticado |
| GET, POST | /usuarios | Listar / criar usuários (ADMIN) |
| GET, POST | /clientes | Buscar por `?nome=` / cadastrar |
| GET, PUT, DELETE | /clientes/{id} | Consultar / atualizar / excluir |
| GET, POST | /veiculos | Filtrar por `?clienteId=` / cadastrar |
| GET, PUT, DELETE | /veiculos/{id} | Consultar / atualizar / excluir |
| GET, POST | /agendamentos | Listar / solicitar ou cadastrar |
| GET | /agendamentos/{id} | Consultar |
| PATCH | /agendamentos/{id}/status | Confirmar ou cancelar |
| POST | /agendamentos/{id}/servico | Converter agendamento confirmado em OS |
| GET, POST | /servicos | Filtrar por `?status=EM_ANDAMENTO` / criar OS |
| GET, PUT | /servicos/{id} | Consultar / atualizar OS aberta |
| PATCH | /servicos/{id}/status | Alterar situação da OS |
| POST | /servicos/{id}/itens | Consumir peça na OS |
| DELETE | /servicos/{id}/itens/{itemId} | Remover item e devolver peça |
| GET, POST | /estoque/pecas | Buscar por `?descricao=` / cadastrar peça |
| GET, PUT | /estoque/pecas/{id} | Consultar / atualizar cadastro da peça |
| POST | /estoque/pecas/{id}/movimentacoes | Entrada ou saída manual |
| GET | /estoque/movimentacoes | Histórico; filtro opcional `?pecaId=` |
| GET | /dashboard | Indicadores e próximos 10 agendamentos ativos |

`201` para criação, `200` para consultas/atualizações, `204` para exclusão, `400` para entrada inválida, `401` sem autenticação válida, `403` sem permissão, `404` ausente e `409` para conflito/regra de negócio. Uma exclusão com vínculos é rejeitada pelo banco para preservar o histórico. Peças e usuários não têm exclusão física por API.

## Regras de negócio

- Cliente possui veículos; placa única, normalizada para maiúsculas e sem hífen, nos formatos antigo/Mercosul. Ano entre 1900 e o próximo ano.
- Agendamentos requerem data futura. Solicitados por cliente nascem SOLICITADO; pela oficina, CONFIRMADO. Não há cálculo de capacidade, intervalo de duração ou impedimento automático de horários coincidentes.
- Agendamento confirmado gera uma única OS. Conversão bloqueia o registro e muda o status para CONVERTIDO na mesma transação.
- OS começa AGENDADO, passa para EM_ANDAMENTO e depois CONCLUIDO. AGENDADO e EM_ANDAMENTO podem ser cancelados. OS encerrada não é editável.
- Valor total = mão de obra + soma de quantidade × preço dos itens. O preço da peça é copiado no momento do consumo, preservando o valor mesmo após alteração do catálogo.
- Peça nova começa com quantidade zero. Para saldo inicial use uma entrada. Atualizar cadastro de peça não permite sobrescrever saldo.
- Consumo na OS e movimentação de estoque são atômicos. Saldo insuficiente desfaz a operação inteira. Bloqueio pessimista impede saídas simultâneas acima do saldo; `@Version` também detecta alterações concorrentes.
- Remover item de OS aberta devolve as peças. Cancelar OS devolve todos os itens remanescentes uma única vez; os itens ficam no histórico. OS cancelada conserva os valores nominais e o estado cancelado, sem representar cobrança.
- Movimentações registram operador, data, motivo e OS quando aplicável. O histórico de movimentações não é editável pela API.
- Datas/horários de negócio usam `LocalDateTime` do servidor. Execute o servidor com o fuso da oficina, conforme os comandos de execução. Envie datas ISO `2026-12-01T14:00:00`, sem sufixo de fuso.
- Não inclui processamento de pagamentos, notificações, emissão fiscal ou controle financeiro: esses recursos não aparecem nas telas fornecidas.


Rotas adicionais da integração:

| Método | Rota | Função |
| --- | --- | --- |
| GET | /api/auth/csrf | Iniciar proteção CSRF antes de login/mutações |
| POST | /api/auth/login | Autenticar e manter sessão |
| POST | /api/auth/logout | Invalidar sessão |
| GET | /api/usuarios/mecanicos | Opções de mecânicos; acesso da oficina |

## Organização do front-end

Os arquivos ficam em `src/main/resources/static/`: `index.html` (login), `pages/` (as seis telas), `css/global.css` e `js/`. `main.js` centraliza API, sessão, CSRF, tratamento de erros, paginação, escapes de HTML e notificações. Cada tela possui script próprio; `servicos.js` é compartilhado pela oficina e área do cliente. Os layouts e menus dos arquivos fornecidos foram aproveitados; os dados estáticos e as funções de simulação foram removidos.

## Testar e empacotar

```bash
mvn test
mvn clean package
java -jar target/mecreis-1.0.0.jar
```

As variáveis do administrador e banco também se aplicam à execução do JAR. Veja `VALIDACAO.md` e `docs/` para o resultado da validação. `examples/requisicoes.http` contém exemplos da API anterior com Basic, que continuam válidos.

Para um projeto já em uso, faça backup do banco e preserve suas variáveis. Esta entrega contém o projeto completo para substituir o código da versão anterior, incluindo as mudanças na configuração de segurança. Não basta copiar apenas os HTML.
