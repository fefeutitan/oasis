# Migração para Java 17 e Spring Boot 2.7

Esta branch inicia a modernização da plataforma a partir do estado consolidado no `master`.

## Alterações

- Java configurado para a versão 17 no Maven.
- Spring Boot atualizado de `2.0.2.RELEASE` para `2.7.18`.
- Driver MySQL atualizado de `mysql:mysql-connector-java` para `com.mysql:mysql-connector-j`.
- `spring-boot-starter-validation` declarado explicitamente.
- JAXB runtime adicionado para compatibilidade com Java moderno.
- Testes migrados de JUnit 4 para JUnit 5.
- Perfil de testes alterado de H2 em arquivo para H2 em memória.
- CI atualizado para executar com Java 17.

## Resultado da validação

Execução local:

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Observações

Esta atualização é uma etapa intermediária. O projeto ainda usa APIs `javax.*` e a configuração antiga do Spring Security. A próxima etapa será migrar para Spring Boot 3, Spring Framework 6, Spring Security 6 e o namespace `jakarta.*`.
