# Análise e propostas de modernização do OASIS

## Diagnóstico da stack atual

- Java 8
- Spring Boot `2.0.2.RELEASE`
- Spring MVC
- Spring Data JPA/Hibernate
- MySQL e H2
- Spring Security
- Thymeleaf e envio de e-mails
- JWT/JJWT não implementado no código atual
- Maven
- Apenas um teste: carregamento do contexto

A aplicação é um monólito REST educacional de pedidos, com uma estrutura razoável para estudo, mas tecnologicamente congelado em 2018.

A documentação atual do Spring Boot exige no mínimo Java 17 para a linha moderna, e a migração do Spring Boot 3 envolve a troca de `javax.*` para `jakarta.*`. A análise original registrou a antiga referência ao JJWT; ela foi removida por não existir implementação JWT no projeto.

## Prioridade alta

### 1. Atualizar Java e Spring Boot

Recomendação:

1. Java 17 ou 21 LTS.
2. Spring Boot 3.x em uma linha atualmente suportada.
3. Spring Framework 6.
4. Spring Security 6.
5. Hibernate 6.
6. Maven atualizado.

A migração exigirá trocar imports como:

```java
javax.persistence.*   -> jakarta.persistence.*
javax.validation.*    -> jakarta.validation.*
javax.servlet.*      -> jakarta.servlet.*
```

Também será necessário substituir APIs antigas do Spring Security, especialmente:

```java
WebSecurityConfigurerAdapter
.authorizeRequests()
.antMatchers()
```

por uma configuração baseada em `SecurityFilterChain`.

Uma etapa intermediária pelo Spring Boot 2.7 pode ajudar a reduzir o risco, mas eu não pararia nela: ela serviria apenas como ponte para a migração ao Boot 3.

### 2. Corrigir a segurança

Embora exista `spring-boot-starter-security` no `pom.xml`, não há implementação de autenticação JWT no código.

Atualmente:

- Não existem endpoints de login.
- Não há filtro JWT.
- Não há `UserDetailsService`.
- Não há usuários ou papéis.
- Não há dependência JJWT no `pom.xml`.
- Todas as rotas não públicas exigem autenticação, mas não há mecanismo de autenticação próprio configurado.
- CSRF está desabilitado globalmente.
- CORS está configurado com defaults permissivos.

É necessário decidir entre:

- autenticação própria com JWT; ou
- OAuth2/OIDC com um provedor externo, como Keycloak, Auth0, Cognito ou outro.

Se JWT próprio for necessário no futuro, deve-se avaliar os módulos atuais do JJWT:

- `jjwt-api`
- `jjwt-impl`
- `jjwt-jackson`

As chaves devem ser fortes e armazenadas fora do repositório. A API atual recomenda validar tokens com uma chave explícita usando `verifyWith(...)`.

### 3. Remover credenciais e dados de produção do código

Há uma URL de banco com usuário e senha diretamente em [application-prod.properties](../src/main/resources/application-prod.properties:2).

Essa credencial deve ser considerada comprometida:

- revogar ou alterar a senha;
- remover a URL do histórico do Git, se necessário;
- usar variáveis de ambiente ou um secret manager;
- nunca armazenar credenciais em arquivos versionados.

Também existem e-mails pessoais configurados em [application.properties](../src/main/resources/application.properties:3).

### 4. Adotar migrations de banco

Hoje o ambiente de desenvolvimento usa:

```properties
spring.jpa.hibernate.ddl-auto=create
```

Isso pode recriar as tabelas e destruir dados.

Recomendação:

- Flyway ou Liquibase;
- `ddl-auto=validate` em produção;
- migrations versionadas;
- banco descartável para testes;
- nunca usar `create` em ambientes persistentes.

Também vale corrigir a URL de produção para o formato JDBC correto e revisar a configuração legada do ClearDB/Heroku.

## Problemas de arquitetura e código

### 5. Não expor entidades JPA diretamente

Vários endpoints retornam entidades diretamente:

```java
ResponseEntity<Categoria>
ResponseEntity<Cliente>
ResponseEntity<Pedido>
ResponseEntity<Produto>
```

Isso pode causar:

- ciclos de serialização;
- exposição involuntária de campos;
- problemas com lazy loading;
- contratos de API acoplados ao banco;
- dificuldade para versionar a API.

Use DTOs de resposta em todos os endpoints, inclusive para detalhes de cliente, pedido e produto.

### 6. Criar DTO específico para criação de pedidos

O endpoint recebe diretamente:

```java
@RequestBody Pedido obj
```

Isso permite que o cliente envie campos que deveriam ser controlados pelo servidor, como:

- id;
- data;
- status do pagamento;
- preço;
- desconto;
- valor calculado.

O ideal é criar algo como `PedidoCreateRequest`, contendo somente:

- cliente;
- endereço;
- produtos;
- quantidades;
- forma de pagamento.

Preços, descontos, totais e datas devem ser calculados exclusivamente no servidor.

### 7. Melhorar a transação de pedidos

Em [PedidoService.java](../src/main/java/com/fefeu/pedidos/services/PedidoService.java:51), o envio de e-mail acontece dentro da transação do pedido.

Isso gera problemas:

- o banco pode ficar aguardando um SMTP lento;
- uma falha de e-mail pode afetar o pedido;
- o pedido pode ser salvo e o e-mail falhar;
- não há retry nem fila.

Melhor abordagem:

1. salvar o pedido;
2. confirmar a transação;
3. publicar um evento `PedidoCriado`;
4. enviar o e-mail de forma assíncrona;
5. registrar falhas e permitir retry.

### 8. Trocar injeção por campo por injeção via construtor

O projeto usa frequentemente:

```java
@Autowired
private AlgumaDependencia dependencia;
```

Prefira construtores. Isso melhora:

- testabilidade;
- imutabilidade;
- clareza das dependências;
- compatibilidade com práticas modernas do Spring.

### 9. Modernizar datas e valores monetários

O projeto usa `Date`, `Calendar` e `Double`.

Recomendações:

- `Instant` ou `OffsetDateTime` para eventos;
- `LocalDate` para datas sem horário;
- `BigDecimal` para preços e valores financeiros;
- timezone explícito na aplicação e no banco.

Usar `Double` em preço, desconto ou total pode gerar erros de precisão.

### 10. Validar e limitar parâmetros de consulta

Os endpoints aceitam livremente:

- `page`;
- `linesPerPage`;
- `orderBy`;
- `direction`.

É recomendável:

- limitar o tamanho máximo da página;
- validar valores negativos;
- aceitar apenas campos permitidos em `orderBy`;
- converter `direction` com tratamento de erro;
- utilizar `Pageable` e `Sort` de forma controlada.

## Testes

Atualmente há apenas [PedidosApplicationTests.java](../src/test/java/com/fefeu/pedidos/PedidosApplicationTests.java:1), que verifica somente o carregamento do contexto.

Adicionar:

- testes unitários de serviços;
- testes dos validadores de cliente;
- testes dos endpoints com MockMvc;
- testes de persistência;
- testes de criação de pedidos;
- testes de regras de boleto e pagamento;
- testes de segurança;
- testes de integração com banco real usando Testcontainers;
- testes de contrato da API.

O build não pôde ser executado no ambiente da análise porque o Maven não conseguiu acessar o Maven Central para baixar dependências.

## Observabilidade e operação

Adicionar:

- Spring Boot Actuator;
- health checks;
- métricas;
- logs estruturados;
- correlation ID;
- tratamento padronizado de erros;
- documentação OpenAPI/Swagger;
- endpoints versionados, por exemplo `/api/v1`;
- Dockerfile e Docker Compose;
- pipeline CI com build, testes e análise de dependências;
- Dependabot ou Renovate;
- OWASP Dependency-Check ou equivalente.

O tratamento de erros também deveria evoluir para um formato baseado em `ProblemDetail`, com mensagens sem detalhes internos da aplicação.

## Organização sugerida

A estrutura atual por tipo técnico funciona, mas uma organização por domínio poderia ficar mais clara:

```text
com.fefeu.oasis
├── pedido
│   ├── PedidoController
│   ├── PedidoService
│   ├── PedidoRepository
│   ├── PedidoEntity
│   └── dto
├── cliente
├── produto
├── pagamento
├── seguranca
├── configuracao
└── compartilhado
```

Também recomendo renomear os pacotes atuais `com.fefeu.pedidos` para algo alinhado ao nome OASIS, caso o projeto realmente passe a usar essa identidade.

## Ordem recomendada de execução

1. Criar uma branch de modernização e documentar o comportamento atual.
2. Remover credenciais e alterar as credenciais expostas.
3. Configurar build e CI.
4. Adicionar testes dos fluxos existentes.
5. Migrar para Java 17 ou 21.
6. Migrar para Spring Boot 3.
7. Migrar `javax` para `jakarta`.
8. Reescrever a configuração de segurança.
9. Implementar autenticação real.
10. Adicionar migrations de banco.
11. Separar entidades de DTOs.
12. Desacoplar envio de e-mails usando eventos.
13. Adicionar observabilidade, OpenAPI e Docker.

## Avaliação geral

O projeto é uma boa base didática e tem um domínio coerente, mas antes de adicionar novas funcionalidades eu priorizaria segurança, credenciais, testes e atualização da plataforma.
