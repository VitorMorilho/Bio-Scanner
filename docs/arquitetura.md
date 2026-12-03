# Arquitetura do BioScanner

Os diagramas estão em [`arquitetura.html`](arquitetura.html). Abra o arquivo no navegador: ele não precisa de servidor, só busca as fontes no Google Fonts.

Versão online (privada): https://claude.ai/artifact/QuPgxwEgxsJMq3KHu96BXc

## O que tem na página

- **Visão geral:** as camadas app, presentation, domain, data e a nuvem, com legenda de cores. Vermelho são telas e ViewModels, verde é o domínio (interfaces em itálico), amarelo são dados e implementações. A seta tracejada quer dizer "implementa".
- **Inicialização:** o Koin carrega os quatro módulos e o banco se preenche com o seed quando o hash muda.
- **Banco de dados:** veja a seção abaixo.
- **Navegação:** Intro → Home → as três abas e as telas de detalhe.
- **Registrar foto:** da captura até salvar, com os passos numerados (metadados, estado, `send()`).
- **Nuvem:** os quatro passos do `ObservationSync` e um segundo diagrama com o ciclo dos estados do registro (`LOCAL`, `PENDING_UPLOAD`, `SYNCED`, `PENDING_DELETE`).
- **Login:** `AuthViewModel` → `AuthRepository` → Supabase, mais o que acontece ao sair da conta e ao excluí-la.
- **Glossário:** do script Python até as telas, passando por assets, Room, repositórios e ViewModels. Inclui a busca com filtros por padrão de cor e por tipo de dentição (enum `Dentition`, lido da coluna `species.dentition`).
- **Classificador:** a peça que ainda não está em uso e a troca de uma linha que vai ligá-la quando o modelo existir.
- **Atualização:** como o app procura versão nova no GitHub.
- **Android × iOS:** tabela com as implementações de cada plataforma.

## Banco de dados

A seção tem dois diagramas, uma tabela e o histórico de migrations:

- **Banco local (`bioscanner.db`, Room versão 5):** as três tabelas com todas as colunas, tipos e chaves.
  - **`species`:** 20 colunas. Os campos curados aceitam nulo.
  - **`species_region`:** liga espécie e estado (UF), com o número de ocorrências.
  - **`observation`:** os registros do usuário. As colunas `status`, `speciesId` e `confidence` aparecem em cinza porque sobraram do fluxo de análise e não são usadas.
  - O `regionId` aponta para o `br_states.json`, que é um arquivo dos assets e não uma tabela.
- **Nuvem (Supabase):** `auth.users`, `profiles`, `observations` e o bucket de fotos, com as chaves estrangeiras.
- **Do aparelho para a nuvem:** uma tabela que mostra para onde vai cada coluna do `observation` local. Por exemplo, `remoteId` vira `id`, a foto vai para o bucket como arquivo e `syncState` fica só no aparelho.
- **Migrations:** o que mudou de v1 a v5.

## Fontes

As colunas vêm das classes `*Entity` em `shared/src/commonMain/kotlin/com/bioscanner/data/local/db/`, dos schemas em `shared/schemas/` e do SQL em `supabase/migrations/`.

Os diagramas foram desenhados à mão e não são gerados do código. Quando mudar o schema ou um fluxo, atualize `arquitetura.html`.
