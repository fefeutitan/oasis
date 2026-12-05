# Comportamento atual do sistema

Documento de referência criado antes da modernização. O objetivo é registrar o comportamento observado no código atual para orientar as alterações e evitar mudanças acidentais de contrato.

## Visão geral

O projeto é uma aplicação monolítica Spring Boot empacotada como JAR. O domínio representa um sistema de vendas com:

- categorias;
- produtos;
- clientes;
- estados e cidades;
- endereços;
- pedidos;
- itens de pedido;
- pagamentos por cartão ou boleto.

A aplicação inicia pela classe `PedidosApplication` e usa o perfil `test` por padrão, definido em `src/main/resources/application.properties`.

## Perfis de execução

### Perfil `test`

- Usa H2 em arquivo no caminho `~/test`.
- Habilita o console H2 em `/h2-console`.
- Exibe SQL e formata as queries.
- Usa `MockEmailService`, que apenas registra o envio no log.
- Popula o banco com dados de exemplo por meio de `DBService`.
- O banco de exemplo é recriado/populado na inicialização do contexto.

### Perfil `dev`

- Usa MySQL em `localhost:3306/curso_spring`.
- Usuário padrão configurado como `root`.
- Usa `spring.jpa.hibernate.ddl-auto=create`.
- Popula o banco com dados de exemplo quando a estratégia é `create`.
- Usa `SmtpEmailService` para envio real de e-mail.
- Exibe SQL e formata as queries.

### Perfil `prod`

- Configura uma conexão MySQL legada em `application-prod.properties`.
- Usa `spring.jpa.hibernate.ddl-auto=none`.
- Não exibe SQL.
- Usa `SmtpEmailService`.
- As credenciais e dados de conexão estão configurados no arquivo versionado e precisam ser tratados como risco de segurança.

## API HTTP atual

Não existe prefixo `/api` nem versionamento explícito.

### Categorias

Base: `/categorias`

- `GET /categorias/{id}`: busca uma categoria.
- `POST /categorias`: cria uma categoria usando `CategoriaDTO`.
- `PUT /categorias/{id}`: atualiza uma categoria usando `CategoriaDTO`.
- `DELETE /categorias/{id}`: remove uma categoria.
- `GET /categorias`: lista categorias como `CategoriaDTO`.
- `GET /categorias/page`: pagina categorias.

Parâmetros de paginação:

- `page`, padrão `0`;
- `linesPerPage`, padrão `24`;
- `orderBy`, padrão `nome`;
- `direction`, padrão `ASC`.

### Produtos

Base: `/produtos`

- `GET /produtos/{id}`: busca um produto.
- `GET /produtos`: pesquisa produtos paginados.

Parâmetros de pesquisa e paginação:

- `nome`, padrão vazio;
- `categorias`, lista de IDs codificada na URL;
- `page`, padrão `0`;
- `linesPerPage`, padrão `24`;
- `orderBy`, padrão `nome`;
- `direction`, padrão `ASC`.

O nome é decodificado por `URL.decodeParam`. Os IDs de categoria são convertidos por `URL.decodeIntList`.

### Clientes

Base: `/clientes`

- `GET /clientes/{id}`: busca um cliente.
- `POST /clientes`: cria cliente usando `ClienteNewDTO`.
- `PUT /clientes/{id}`: atualiza cliente usando `ClienteDTO`.
- `DELETE /clientes/{id}`: remove cliente.
- `GET /clientes`: lista clientes como `ClienteDTO`.
- `GET /clientes/page`: pagina clientes.

Os parâmetros de paginação seguem o mesmo padrão de categorias.

### Pedidos

Base: `/pedidos`

- `GET /pedidos/{id}`: busca um pedido.
- `POST /pedidos`: cria um pedido recebendo diretamente a entidade `Pedido`.

No cadastro do pedido, o servidor:

1. ignora o ID recebido e define o ID como nulo;
2. define o instante atual;
3. busca o cliente pelo ID informado;
4. força o pagamento para `PENDENTE`;
5. associa o pagamento ao pedido;
6. calcula vencimento de boleto para sete dias depois;
7. salva o pedido e o pagamento;
8. busca os produtos novamente no banco;
9. força desconto para `0.0`;
10. copia o preço atual dos produtos;
11. associa os itens ao pedido;
12. salva os itens;
13. envia e-mail HTML de confirmação.

O envio do e-mail ocorre dentro do método transacional de criação do pedido. Se o envio HTML falhar por `MessagingException`, há tentativa de envio de e-mail simples.

## Segurança atual

- Spring Security está habilitado.
- `GET /produtos/**` e `GET /categorias/**` são públicos.
- `/h2-console/**` é público.
- As demais requisições exigem autenticação.
- A política de sessão é stateless.
- CSRF está desabilitado.
- CORS usa `applyPermitDefaultValues()` para todas as rotas.
- O frame option é desabilitado quando o perfil ativo contém `test`, para permitir o console H2.

Não há dependência JJWT nem foram encontrados endpoints de login, filtro JWT, `UserDetailsService` ou outra implementação própria de autenticação baseada em token.

## Persistência e modelo

- `spring.jpa.open-in-view=false`, evitando manter a sessão JPA aberta durante a serialização das respostas HTTP.

O modelo usa JPA com IDs inteiros e relacionamentos entre entidades:

- `Cliente` possui endereços e pedidos.
- `Estado` possui cidades.
- `Cidade` pertence a um estado.
- `Produto` possui categorias e itens de pedido.
- `Categoria` possui produtos.
- `Pedido` pertence a cliente e endereço, possui pagamento e itens.
- `Pagamento` possui especializações para cartão e boleto.
- `ItemPedido` usa chave composta formada por pedido e produto.

Produtos, itens e pagamentos usam `Double` para valores financeiros. Datas usam `java.util.Date` e `Calendar`.

## Respostas e erros

Os endpoints usam respostas HTTP convencionais em vários casos:

- `201 Created` para criação;
- `204 No Content` para atualização e exclusão;
- `200 OK` para consultas;
- `404` para `ObjectNotFoundException`;
- `400` para `DataIntegrityException` e falhas de validação.

O formato de erro próprio contém `status`, `msg` e `timeStamp`. Erros de validação também contêm uma lista de campos com mensagens.

Não há, no handler global observado, tratamento específico para todas as exceções de infraestrutura ou falhas inesperadas.

## E-mails

O sistema possui dois comportamentos:

- `MockEmailService` no perfil `test`, que apenas grava mensagens no log;
- `SmtpEmailService` no perfil `dev` e na configuração de produção.

Há e-mail simples e e-mail HTML usando o template `templates/email/confirmacaoPedido.html`.

## Dados de exemplo

Na inicialização do perfil `test`, o sistema insere dados fixos, incluindo:

- sete categorias;
- onze produtos;
- dois estados;
- três cidades;
- um cliente;
- dois endereços;
- dois pedidos;
- pagamentos de cartão e boleto;
- três itens de pedido.

Isso é adequado para demonstração, mas não deve ser mantido como mecanismo de inicialização de ambientes persistentes.

## Testes existentes

Existe apenas o teste `PedidosApplicationTests.contextLoads`, que verifica se o contexto Spring consegue ser carregado.

Não foram encontrados testes automatizados específicos para:

- endpoints;
- autenticação;
- regras de pedido;
- pagamentos;
- validações;
- persistência;
- envio de e-mail.

## Pontos a preservar durante a modernização

Antes de alterar contratos, devem ser preservados ou explicitamente revisados:

- os caminhos atuais dos endpoints;
- os códigos HTTP de criação, atualização e exclusão;
- os parâmetros de paginação;
- a pesquisa de produtos por nome e categorias;
- o cálculo de vencimento do boleto em sete dias;
- o recálculo de preços no servidor;
- a população de dados de exemplo somente para desenvolvimento/testes;
- o fallback de e-mail HTML para texto simples.

## Limitações desta linha de base

Este documento foi elaborado por inspeção estática do código. O build não foi executado com sucesso durante a análise porque o ambiente não conseguiu baixar dependências do Maven Central. Portanto, o comportamento descrito representa o comportamento pretendido e implementado no código, mas ainda precisa ser confirmado por testes executáveis antes da migração.
