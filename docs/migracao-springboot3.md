# Migração para Spring Boot 3

Esta branch conclui a migração da aplicação para a linha moderna do Spring Boot.

## Alterações

- Spring Boot atualizado para `3.5.16`.
- Spring Framework atualizado para 6.x via gerenciamento do Boot.
- Spring Security atualizado para 6.x.
- Hibernate atualizado para 6.x.
- Imports `javax.persistence`, `javax.validation`, `javax.servlet` e `javax.mail` migrados para `jakarta.*`.
- `WebSecurityConfigurerAdapter` substituído por `SecurityFilterChain`.
- `authorizeRequests`/`antMatchers` substituídos por `authorizeHttpRequests`/`requestMatchers`.
- Sessões continuam stateless e os endpoints `health` e `info` do Actuator permanecem públicos.
- JJWT `0.7.0` removido porque não havia implementação JWT utilizando a dependência.
- Surefire atualizado para `3.5.5`, garantindo descoberta dos testes JUnit 5.

## Validação

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Próximos pontos

- implementar autenticação real, caso necessária, usando uma solução JWT atual ou OAuth2/OIDC;
- revisar a política de CORS e os detalhes de autorização;
- executar análise de dependências e segurança;
- avaliar a atualização do Java 17 para Java 21 LTS.
