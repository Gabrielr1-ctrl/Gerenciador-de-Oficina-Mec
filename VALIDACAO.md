# Validação — integração front-end/back-end

Executada em 23/11/2026 com Java 21.0.13.1, Maven 3.9.9 e Spring Boot 3.5.7.

- 16 testes de integração Java aprovados: 0 falhas, 0 erros e 0 ignorados.
- Os 11 testes anteriores de API continuam aprovados: validação, permissão por proprietário, paginação, cadastros, conversão de agendamento, consumo e estorno de estoque, encerramento da OS e concorrência.
- 5 testes de sessão e entrega estática aprovados: login persistente entre páginas, renovação do ID de sessão, exigência de CSRF, logout, rejeição de senha incorreta e disponibilidade dos HTML/CSS/JavaScript.
- Build e geração do JAR executável concluídos.
- Sintaxe de todos os arquivos JavaScript verificada com `node --check`.
- Teste automatizado de DOM executou os HTML/JS reais contra uma aplicação Spring Boot real, com banco H2 isolado: login administrativo, navegação, cadastro/edição de cliente, cadastro de veículo, peça, entrada de estoque, exibição de erro de saldo insuficiente, criação de OS, consumo de peças, total, início/conclusão, saldo resultante, criação de acesso, logout, login do cliente, seu histórico, solicitação/cancelamento de agendamento e bloqueio de acesso a estoque.
- No teste de DOM não houve erros JavaScript; localStorage e sessionStorage permaneceram vazios.

Evidências em `docs/resultado-testes.txt`, `docs/resultado-testes-sessao.txt` e `docs/resultado-teste-interface.txt`. A suíte da interface está em `tests/frontend/` e é opcional.

## Limites

O ambiente oferece Java 21 sem JDK completo; a compilação foi feita com Eclipse ECJ 3.37.0 via plugin Maven em um POM temporário com os mesmos fontes e dependências. O `pom.xml` entregue usa o compilador padrão do Maven e requer JDK 21 completo. O POM temporário não faz parte do pacote.

A execução usou H2. O perfil MySQL está configurado, mas não foi executado contra um servidor MySQL neste ambiente.

Não foi possível executar Chromium neste ambiente. O teste de interface usou jsdom e não cobre renderização visual, responsividade ou o comportamento nativo de navegação e diálogos de um navegador. As funcionalidades de sessão e segurança foram verificadas separadamente pela suíte Java e por requisições HTTP reais.
