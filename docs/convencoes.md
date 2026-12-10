# Convenções do projeto rqbiblioteca

Este documento registra as decisões de arquitetura e de padrão do projeto, com o porquê de cada uma, para quem for dar manutenção.

## 1. Camadas

Fluxo: `Controller → Service → Repository`.

- **Controller:** recebe a requisição, aciona `@Valid` e repassa ao service do próprio recurso. Não tem regra de negócio e não conhece outros services.
- **Service:** regras de negócio e normalização. É o dono da transação (`@Transactional`).
- **Repository:** acesso ao banco. Só ganha método novo quando a regra precisa buscar por um campo que não seja o id.
- **Injeção:** sempre por construtor, com campos `private final`.

## 2. Validar x normalizar

| | O que faz | Onde |
|---|---|---|
| Validar | rejeita o dado ruim | DTO de entrada com `@Valid` (antes do service) |
| Normalizar | arruma o dado aceito antes de gravar | service (`trim`) |

- `@NotBlank` só para `String`; para número use `@NotNull`.
- Regra que olha só o próprio valor fica no DTO (ex.: `@Min(1800)`); regra que depende de data atual, de outro registro ou do banco fica no service.
- Caso de borda conhecido: `" A "` passa no `@Size(min = 2)` e vira `"A"` depois do `trim`.

## 3. Códigos HTTP e exceções

| Status | Exceção | Quando |
|---|---|---|
| 404 | `ResourceNotFoundException` | o recurso da URL não existe |
| 409 | `ConflictException` | conflito de unicidade ou de estado (ex.: nome de categoria duplicado) |
| 422 | `BusinessException` | regra de negócio violada, independente do banco (ex.: ano maior que o atual, autor ou categoria informados que não existem) |
| 422 | `MethodArgumentNotValidException` | validação do DTO (`@Valid`), com a lista `errors` |
| 400 | `DatabaseException` | violação de integridade ao apagar (**a revisar como 409**) |
| 500 | `IllegalStateException` | falha do sistema, não do usuário (ex.: autor padrão "Anônimo" ausente) |

Regra de decisão:

- Precisa olhar dado guardado no banco: tende a **409**.
- Regra independente do banco: **422**.
- Estado do sistema que não deveria acontecer: **500**.

Padrões:

- Uma exceção por status: a mensagem carrega o detalhe.
- Classe de exceção e método do handler sempre juntos, com nome do método em minúsculo (ex.: `conflictException`).
- Mensagens de erro **sem ponto final**.
- Corpo do erro: `timestamp`, `status`, `error`, `path` (e `errors` com `fieldName` e `message` na validação).
- Mensagens com limites usam `{min}` e `{max}`.

## 4. Caixa e normalização dos campos

- Nome de categoria e de autor: só `trim`, sem mudar a caixa.
- Unicidade sem diferenciar caixa: índice único por `lower(...)` no banco e `existsBy...IgnoreCase` no repository.
- E-mail em minúsculas e número da carteirinha em maiúsculas: **(a confirmar)**.

## 5. DTOs

- Entrada e saída separadas quando os dados diferem (ex.: `LivroRequestDTO` e `LivroDTO`).
- DTO de saída aninha só versões **Min** (`AutorMinDTO`, `CategoriaMinDTO`) para evitar excesso de dados e N+1.
- Listagens devolvem DTO resumido (`LivroMinDTO`), paginado (`Page`, com `VIA_DTO`).
- `Set` quando a unicidade importa (campo N:N da entidade, ids de entrada); `List` para 1:N e listas de saída.

## 6. Padrões do service

- **Update:** busca com `findById` e `orElseThrow` (404), altera a entidade e **não chama `save`** (dirty checking dentro do `@Transactional`).
- **Conversão para DTO** dentro do método transacional (`open-in-view=false`, relações são *lazy*).
- **Delete:** `findById` (404), validações, `deleteById(id)` e `flush()` dentro de `try`; `DataIntegrityViolationException` vira `DatabaseException`.
- **Coleções (N:N):** altere pelo getter (`clear()` e `addAll()`), para o Hibernate rastrear; associação única (N:1) usa setter.
- **Nunca** `new` de entidade que já existe no banco: busque e use a encontrada.
- **Método privado compartilhado** (`copyRequestToEntity`) para insert e update.

## 7. Banco e migrations

- Tabelas com prefixo `tb_`; nomes de índice `idx_`, chave estrangeira `fk_`, única `uk_`, check `ck_`.
- Flyway: **V1** estrutura inicial, **V2** dados e regras iniciais (inclui índices únicos por `lower`), **V3 em diante** ajustes. **Migration já aplicada nunca se edita.**
- `ddl-auto=validate`; `GenerationType.IDENTITY`.
- Credenciais só em variáveis de ambiente, nunca em arquivo versionado.

## 8. Regras de domínio

- **Autor "Anônimo"** (reservado): não pode ser alterado, apagado nem duplicado (422). Livro sem autor informado recebe o Anônimo, buscado **por nome** (constante `AutorService.NOME_RESERVADO`).
- **Livro:** autor obrigatório (Anônimo por padrão); categorias opcionais (lista vazia é válida); autor ou categoria informados e inexistentes: 422.
- **anoPublicacao:** opcional; mínimo 1800 (DTO); máximo o ano atual (service, 422). Significado do campo (edição ou obra original): **(a confirmar)**.

## 9. Pendências

- Revisar o 400 do `DatabaseException` como 409.
- Duas requisições simultâneas com o mesmo nome (flush no `try`).
- Etapa 3: N+1 no `findById` do Livro, uso de `upper()` x índice `lower()`, três índices adiados (`tb_livro_categoria.livro_id`, `tb_avaliacao.membro_id`, `tb_membro_role.role_id`) e revisão do padrão do `delete`.