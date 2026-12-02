# Banco de Sementes (SeedTracker) — Trabalho Final DBE

API REST (Java 25, Spring Boot 4, PostgreSQL) para registro de variedades crioulas de sementes, guardiões e comunidades.

## Escopo individual (imagem do enunciado)
| Tipo | Tabela | Endpoint |
|---|---|---|
| Domínio (`td_`) | `bs.td_categoria_semente` | `/api/categorias-semente` |
| Forte (`tb_`) | `bs.tb_variedade_semente` | `/api/variedades-semente` (+ `/pesquisa`) |
| Associativa (`ta_`) | `bs.ta_guardiao_comunidade` | `/api/guardioes-comunidades` |
| Extra (`tb_`) | `bs.tb_guardiao`, `bs.tb_comunidade` | `/api/guardioes`, `/api/comunidades` |



## Como executar
Pré-requisitos: JDK 25 e PostgreSQL rodando em `localhost:5432`.

```bash
export DB_PASSWORD=sua_senha     # usuário padrão: postgres (DB_USERNAME)
./mvnw spring-boot:run
```
Na primeira execução o banco `banco_sementes` e o schema `bs` são criados automaticamente
(`DatabaseBootstrap`, desligável com `DB_AUTO_CREATE=false`; o usuário precisa de permissão CREATEDB),
e as tabelas por `src/main/resources/db/schema.sql` (idempotente). O Hibernate só valida (`ddl-auto: validate`).

Variáveis: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_AUTO_CREATE`, `JWT_SECRET`.
Swagger: http://localhost:7777/swagger-ui.html

> Se você já rodou versões anteriores (tabelas criadas pelo Hibernate), execute `DROP SCHEMA bs CASCADE;` uma vez
> para que as constraints sejam recriadas com os nomes do dicionário (`pk_`, `fk_`, `uk_`).
> A senha antiga do repositório foi exposta no histórico do Git: troque-a.

## Critérios do enunciado → onde está
- **Dicionário de dados** (prefixos td_/tb_/ta_, atributos idt_/cod_/nme_/dta_/vlr_/qtd_/flg_/dsc_/eml_/cpf_…, constraints `pk_/fk_/uk_`): `model/` e `db/schema.sql`.
- **Regras de negócio com `@Transactional`**: `service/` (ex.: inativar guardião inativa seus vínculos; não excluir categoria/guardião/comunidade com vínculos; vínculo ativo exige guardião ativo).
- **Controllers + Records/DTOs + Mappers**: `controller/`, `dto/` (records), `mapper/`.
- **Validação e tratamento de exceções**: Bean Validation (`@Cpf`, `@CoordenadasCompletas`, faixa de coordenadas do Brasil, UF, bioma) e `exception/GlobalExceptionHandler` (RFC 9457 Problem Details).
- **Recursos Java modernos**: virtual threads, records, `sealed class DominioException` + `switch` com pattern matching.
- **Endpoints paginados e busca dinâmica** (solo/clima/nome/categoria/ativa) via JPA `Specification`: `GET /api/variedades-semente/pesquisa`.

## Limitações
- Endpoints `/api/**` estão abertos (`permitAll`); as classes JWT existem, mas não há endpoint de login.
- Este código foi alterado sem poder compilar no ambiente de geração: rode `./mvnw clean verify` e corrija eventuais ajustes de import.
