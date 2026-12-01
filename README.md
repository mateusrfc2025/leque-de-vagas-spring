# Leque de Vagas — a API

Projeto do curso **Introdução ao Spring Boot** (NickDev). É o outro lado do
mural de vagas: o programa que guarda as vagas, as empresas e as pessoas, e as
entrega para quem pedir.

A tela que consome esta API é
[lequedevagas-web](https://github.com/Um-Leque-de-Tecnologia/lequedevagas-web).

## Rodar

Antes da primeira vez, configure o banco (seção **O banco**, logo abaixo).

```bash
./mvnw spring-boot:run     # Mac e Linux
mvnw.cmd spring-boot:run   # Windows
```

Precisa de **JDK 21**. Sobe em <http://localhost:8080> — procure a linha
`Tomcat started on port 8080` no log.

Depois de subir, abra o `requisicoes.http` e clique em **Send Request** em cima
de cada chamada (IntelliJ roda direto; no VS Code, instale a extensão REST Client).

## O banco

Os dados ficam num PostgreSQL no Supabase e sobrevivem ao reinício da aplicação.

1. Crie um projeto em <https://supabase.com/dashboard>, região **South America (São Paulo)**.
   Copie a senha do banco na hora: ela não aparece de novo.
2. No projeto, clique em **Connect → Session pooler** e anote host, porta (5432),
   database (`postgres`) e user (formato `postgres.<referência-do-projeto>`).
   Use o pooler, não a conexão direta, que pode falhar em redes só IPv4.
3. Copie o `.env.example` para `.env` (na raiz, ao lado do `pom.xml`) e preencha
   `DB_URL`, `DB_USER` e `DB_PASSWORD`. O `.env` está no `.gitignore` e **nunca**
   vai para o GitHub. Se a senha vazar, troque-a no Supabase.
4. `spring.jpa.hibernate.ddl-auto=update`: cria as tabelas e colunas que faltam e
   nunca apaga dados, então o que foi gravado sobrevive ao reinício.

Na subida, os scripts `dados/empresas.sql`, `dados/vagas.sql`, `dados/tecnologias.sql`,
`dados/pessoas.sql` e `dados/candidaturas.sql` (nessa ordem) carregam os dados iniciais só
se eles ainda não existirem, então nada se duplica.

### Migração da aula 07 (só para banco criado antes da aula 07)

Na aula 07 a vaga trocou o texto `empresa_slug` por uma chave estrangeira `empresa_id`.
O `ddl-auto=update` cria colunas novas, mas não converte nem apaga colunas antigas, então
quem já tinha o banco da aula 05 roda isto **uma vez** no SQL Editor do Supabase, **antes**
de subir a aplicação:

```sql
DELETE FROM vaga WHERE empresa_slug NOT IN (SELECT slug FROM empresa);
ALTER TABLE vaga ADD COLUMN IF NOT EXISTS empresa_id bigint;
UPDATE vaga SET empresa_id = (SELECT e.id FROM empresa e WHERE e.slug = vaga.empresa_slug);
ALTER TABLE vaga ALTER COLUMN empresa_id SET NOT NULL;
ALTER TABLE vaga DROP COLUMN empresa_slug;
```

Banco novo (clone limpo) não precisa disso: o Hibernate já cria a tabela certa.

### Medição do SQL (frente 4)

Medido com a carga inicial (12 vagas), contando as linhas `Hibernate:` do log.
"Vagas que atravessam a rede" = quantas linhas de vaga o banco manda para o Java.

| Chamada | Aula 05: selects | Aula 05: vagas lidas | Aula 08: selects | Aula 08: vagas lidas | Linhas devolvidas |
| --- | --- | --- | --- | --- | --- |
| `GET /vagas/busca?area=Dados` | 1 (sem `where`) | 12 | 1 (com `where`) | 3 | 3 |
| `GET /vagas/busca?area=Front-end&aceitaIniciante=true` | 1 (sem `where`) | 12 | 1 (com `where`) | 3 | 3 |
| `GET /vagas/busca?area=Design` | 1 (sem `where`) | 12 | 1 (com `where`) | 0 | 0 |
| `GET /estatisticas` | 1 (sem `where`) | 12 | 5 (`count` / `group by`) | 0 | só números |

Na aula 05 o banco devolvia **todas** as vagas e o Java filtrava com `stream`. Na aula 08
quem filtra e conta é o banco: com 100 mil vagas, só as 3 que interessam atravessam a rede.

### O N+1 (frente 4, aula 07)

Medido num branch de rascunho: `@EntityGraph` comentado e `open-in-view=true` só para medir.

| Rota | Sem grafo | Com grafo |
| --- | --- | --- |
| `GET /vagas` | 18 | 1 |
| `GET /vagas/1` | 3 | 1 |
| `GET /vagas/busca?area=Dados` | 6 | 1 |
| `GET /estatisticas` | 6 | 1 |
| `GET /pessoas/1/candidaturas` | 6 | 2 |
| `GET /empresas/coral-labs/vagas` | 4 | 4 |

A última rota não melhorava na aula 07 porque lia por `empresa.vagas()`, que o grafo não
cobre. Na aula 08 ela passou a usar `findByEmpresaSlugOrderById` (com grafo) e caiu para
**2 selects** (a empresa + as vagas).

> Os números acima são os de referência do curso; confira no seu log e ajuste se der diferente.

## Mudanças de contrato

- **Aula 05:** o `id` da vaga deixou de ser UUID (texto) e virou número (`"id": 1`).
- **Aula 07:** a vaga ganhou `"tecnologias": ["Java", "Spring Boot"]` na resposta e aceita
  `tecnologias` (nomes) no POST e no PUT. `empresaSlug` continua igual na entrada e na saída.
  Empresa ou tecnologia que não existe agora dá **400** (antes a vaga era criada mesmo assim).
- **Aula 08:** `GET /vagas` deixou de devolver uma lista e passou a devolver uma página:

```json
{
  "conteudo": [ { "id": 1, "titulo": "..." } ],
  "pagina": 0,
  "tamanho": 5,
  "totalDeElementos": 12,
  "totalDePaginas": 3
}
```

Parâmetros: `page` (começa em 0), `size` (padrão 5, máximo 20) e `sort` (ex.: `titulo,asc`).
Ordenar por campo que não existe dá 400.
- **Aula 08:** `/estatisticas` ganhou `porEmpresa`.
- **Aula 08:** `DELETE /pessoas/{id}` apaga junto as candidaturas da pessoa.

## As quatro frentes

| Aluno          | Frente | Recurso | Arquivos |
|----------------| --- | --- | --- |
| Lucas Ramalho  | 1 | Vaga | `Vaga`, `VagaRepository`, `VagaService`, `VagaController` |
| Mateus Ramalho | 2 | Empresa | `Empresa`, `EmpresaRepository`, `EmpresaService`, `EmpresaController` |
| Mateus Ramalho | 3 | Pessoa | `Pessoa`, `PessoaRepository`, `PessoaService`, `PessoaController` |
| Lucas Ramalho  | 4 | Busca e números | `BuscaService`, `BuscaController`, `EstatisticasService`, `EstatisticasController` |



## Estrutura

```
requisicoes.http                 todas as chamadas, com o status esperado
.env.example                     modelo do .env (sem senha)
pom.xml                          Spring Boot 3.5.6, Java 21, Data JPA, PostgreSQL
src/main/
├── java/br/edu/faculdade/vagas/
│   ├── VagasApplication.java
│   ├── Vaga.java                frente 1 · @ManyToOne Empresa, @ManyToMany Tecnologia
│   ├── VagaRepository.java      @EntityGraph, paginação, busca com @Query, contagens
│   ├── VagaService.java         @Transactional; PUT sem save (dirty checking)
│   ├── VagaController.java      GET paginado (Pagina)
│   ├── Tecnologia*.java         catálogo (nome único)
│   ├── Empresa*.java            frente 2 · slug único; /empresas/{slug}/vagas
│   ├── Pessoa*.java             frente 3 · e-mail único; DELETE apaga as candidaturas junto
│   ├── Candidatura*.java        frente 3 · /pessoas/{id}/candidaturas (+ /lote)
│   ├── LoteDeCandidaturas.java  várias candidaturas numa transação
│   ├── BuscaService.java        frente 4 · 5 filtros no where do banco
│   ├── EstatisticasService.java frente 4 · contagens no banco (group by)
│   ├── Contagem.java            projeção (chave, total)
│   ├── Pagina.java              nosso formato de página
│   ├── CampoInvalido.java       vira 400 com "campos"
│   ├── RecursoJaExiste.java     vira 409
│   ├── RecursoEmUso.java        vira 409 "Recurso em uso"
│   └── TratadorDeErros.java     Problem Details para 400 e 409
└── resources/
    ├── application.properties
    └── dados/                   empresas, vagas, tecnologias, pessoas, candidaturas (.sql)
```

## O que foi aprendido na Frente 1 — Lucas Ramalho

- Aula 02: CRUD completo de vagas (GET, POST, PUT e DELETE) com `ResponseEntity`,
  `201 Created` + `Location`, `204 No Content` e `404 Not Found`.
- Aula 05: a vaga saiu da lista em memória e foi para o PostgreSQL com JPA.
  O id deixou de ser `UUID` (String) e passou a ser `Long`, numerado pelo banco.
  Um id que não é número (`/vagas/abc`) devolve 400 em Problem Details.

## Licença

Material didático do NickDev. Use para estudar, cite quando reaproveitar.