# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Français](README.fr.md) | **Português (Brasil)** | [Türkçe](README.tr.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

**Transforme qualquer mob em uma loja totalmente personalizada.** Aldeões, Comerciantes errantes, Aldeões zumbis, Zumbis, Creepers, Vacas, Golens de ferro, Porcos... se é um mob vivo que pode ser gerado, ele pode vender seus itens. Cada lojista tem suas próprias trocas ilimitadas, equipamento, nome e aparência, sem as limitações do sistema de comerciantes do vanilla. Tudo o que os jogadores veem é **traduzido para 11 idiomas** e se adapta ao idioma do cliente de cada jogador.

**[Baixe no Modrinth](https://modrinth.com/plugin/shopkeeperplus)**: obrigado a todos por quase 2000 downloads no primeiro mês!

## Compatibilidade

*   **Plataforma:** PaperMC (e forks como Purpur / Pufferfish)
*   **Versão do Minecraft:** 1.20.5+ até 26.3+
*   **Versão do Java:** Java 21 ou superior (Java 25 recomendado para Paper 26.1+)

---

## Recursos

### 1. Lojas com qualquer mob
*   **Qualquer mob vivo pode ser lojista:** `/shopkeep type <entity>` aceita qualquer entidade viva que possa ser gerada (por exemplo `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Troque o mob quando quiser:** `/shopkeep changetype <name> <type>` troca o mob mantendo todas as trocas, o equipamento e as configurações.
*   **Lojistas seguros:** IA desativada, invulneráveis, silenciosos, sem colisão, sem drops e nunca desaparecem.
*   **Modo bebê para todo mob que tem forma de filhote:** ao contrário do vanilla, bebês podem negociar!
*   **Extras para aldeões:** altere a cor do distintivo (níveis 1-5), a profissão e o bioma (tipo de aldeão). Aldeões zumbis podem mudar de profissão.
*   **Editor de equipamento:** dê a qualquer lojista armadura, armas ou itens nos espaços de cabeça, peito, pernas, pés, mão principal e mão secundária.
*   **Nomes personalizados:** renomeie lojistas com códigos de cor (`&`). O nome fica oculto até você olhar para o lojista.
*   **Olhar para o jogador:** os lojistas viram suavemente para o jogador mais próximo em até 8 blocos (jogadores em vanish ou invisíveis são ignorados).
*   **Compatível com WorldGuard:** os lojistas são gerados mesmo em regiões com `mob-spawning: deny`.

### 2. Editor de trocas avançado
*   Abra o editor com **Shift + clique direito** em um lojista.
*   **9 trocas por página**, até **20 páginas** (180 trocas personalizadas por loja).
*   **Layout vertical simples**, uma troca por coluna:

    | Linha do editor | Espaços | Item |
    | :--- | :--- | :--- |
    | Linha superior | 0-8 | **Item recebido** (o que o jogador ganha) |
    | Linha do meio | 9-17 | **Segundo item necessário** (opcional) |
    | Linha inferior | 18-26 | **Primeiro item necessário** |

*   Os itens nunca «pulam» para outro espaço ao salvar. As trocas são salvas ao fechar o editor ou mudar de página.
*   **Comparação exata de itens:** os itens são armazenados e comparados como dados Base64 completos, então descrição, encantamentos, nomes e todos os outros componentes de dados precisam corresponder exatamente.
*   **Botões do editor:** equipamento, renomear, alternar aberto/fechado (bandeira verde/vermelha), mover o lojista, excluir, modo bebê e as opções de aldeão.

### 3. Interface de loja personalizada
*   Uma interface feita sob medida, sem os limites da tela de comércio do vanilla: **usos ilimitados** em cada troca.
*   **Lista de trocas:** até 18 trocas por página, com botões de página anterior/próxima.
*   **Tela de confirmação:** clique em uma troca que você pode pagar para abrir uma pequena tela com o nome do lojista como título:

    `Voltar | vidro | Item 1 | vidro | Item 2 | seta | Comprar`

    Ela mostra os itens necessários e quantos você possui. Clique em **Comprar** para comprar. Se você puder pagar a mesma troca de novo, continua na tela e pode comprar repetidamente. Caso contrário, volta para a lista de trocas.
*   Se você não tiver todos os itens necessários, o lojista diz «não» e a tela de confirmação não abre.
*   **Nada fica guardado dentro da interface.** Seus itens só são retirados no momento em que você clica em Comprar, e seu inventário é verificado de novo logo antes de a troca ser concluída.

### 4. Proteção contra exploits
*   **Itens da interface da loja não podem ser retirados**, com nenhum tipo de clique: Shift+clique, arrastar, clique duplo, teclas numéricas, clique do meio no criativo e pacotes do inventário criativo.
*   **Protegido contra cliques em spam** e trapaças do tipo «fast use»: reabrir a loja repetidamente não destrava a interface.
*   Itens exclusivos da interface são marcados e **removidos automaticamente** se forem parar em um inventário, no chão ou no cursor. Isso também limpa itens que vazaram em versões antigas.
*   As interfaces do editor e de equipamento são protegidas contra os mesmos truques.

### 5. Suporte a vários idiomas
*   **11 idiomas** incluídos: inglês, chinês simplificado, chinês tradicional, russo, alemão, espanhol, francês, português do Brasil, turco, japonês e coreano.
*   **Modo automático (padrão):** cada jogador vê o plugin no idioma do seu cliente Minecraft. O console usa o idioma do sistema do servidor. Idiomas sem suporte usam o inglês.
*   **Modo manual:** os jogadores escolhem um idioma com `/shopkeep lang <código>` e voltam à detecção automática com `/shopkeep lang auto`. A escolha é lembrada após reinicializações.
*   **Tudo é traduzido:** mensagens de chat, títulos de interfaces, nomes e descrições de botões, ajuda de comandos e a palavra usada para cancelar uma renomeação.
*   **Fácil de estender:** os arquivos de tradução são YAML simples em `plugins/ShopKeeperPlus/language/`. Edite-os ou adicione seu próprio idioma sem mexer no código (veja a seção Idiomas abaixo).

### 6. Dados e confiabilidade
*   **Armazenamento em YAML:** cada lojista é salvo em `plugins/ShopKeeperPlus/shopdata/<nome_aleatório>.yml`.
*   **Reaparecimento automático:** lojistas ausentes reaparecem nos locais salvos após uma reinicialização ou recarga do plugin (e são verificados a cada 30 segundos).
*   **Limpeza de órfãos:** entidades duplicadas que sobraram são removidas automaticamente quando os chunks são carregados.
*   **Status aberto/fechado:** desative temporariamente as trocas de um lojista com a bandeira no editor.
*   **Métricas anônimas:** o plugin usa o [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260). Nenhum dado pessoal ou conteúdo de loja é enviado. Donos de servidor podem desativar em `plugins/bStats/config.yml`.

---

## Comandos

| Comando | Descrição |
| :--- | :--- |
| `/shopkeep` | Gera um lojista aldeão padrão na sua posição. |
| `/shopkeep type <entity>` | Gera um lojista de qualquer mob vivo (por exemplo `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Exclui o lojista e remove seu arquivo YAML. |
| `/shopkeep movehere <name>` | Move o lojista para a sua posição atual. |
| `/shopkeep tp <name>` | Teleporta você até a posição do lojista. |
| `/shopkeep rename <name> <newName>` | Renomeia o lojista e seu arquivo YAML. Aceita códigos de cor (`&`). |
| `/shopkeep changetype <name> <type>` | Muda o mob de um lojista existente e o gera de novo. As trocas são mantidas. |
| `/shopkeep lang [Auto\|<language>]` | Muda **o seu** idioma (por exemplo `de`, `ru`, `zh_CN`, `zh_TW`) ou volta para `Auto`. Sem argumento, mostra seu idioma atual e os disponíveis. Disponível para todos por padrão. |
| `/shopkeep reload` | Recarrega o plugin, incluindo todos os arquivos de idioma. |

Aliases: `/sok`, `/shopk`

---

## Permissões

| Permissão | Padrão | Descrição |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Acesso ao comando `/shopkeep` e a todos os subcomandos, exceto `lang`. |
| `shopkeeperplus.editor` | `op` | Acesso à interface do editor com **Shift + clique direito**. |
| `shopkeeperplus.lang` | `true` | Acesso a `/shopkeep lang` (mudar o seu próprio idioma). |

---

## Idiomas

| Código | Idioma |
| :--- | :--- |
| `en` | English (padrão / alternativo) |
| `zh_CN` | 简体中文 |
| `zh_TW` | 繁體中文 |
| `ru` | Русский |
| `de` | Deutsch |
| `es` | Español |
| `fr` | Français |
| `pt_BR` | Português (Brasil) |
| `tr` | Türkçe |
| `ja` | 日本語 |
| `ko` | 한국어 |

`/shopkeep lang` também aceita o nome do idioma (`Deutsch`, `German`, `chinese simplified`) e códigos curtos (`zh` → `zh_CN`, `pt` → `pt_BR`).

### Como o idioma é escolhido
1. O idioma que você escolheu manualmente com `/shopkeep lang <código>`, se houver.
2. Caso contrário, **Auto**: o idioma do seu cliente Minecraft (`zh_TW`, `zh_HK` e `zh_MO` usam chinês tradicional; as demais variantes de chinês usam simplificado).
3. Caso contrário, inglês.

Qualquer chave ausente em um arquivo de idioma usa automaticamente o inglês, então uma tradução parcial nunca mostra chaves brutas.

### Editar ou adicionar um idioma
Na primeira inicialização, os arquivos de tradução incluídos são copiados para `plugins/ShopKeeperPlus/language/`. Arquivos existentes **nunca são sobrescritos**, então suas edições ficam seguras nas atualizações.

*   **Editar um idioma:** abra, por exemplo, `plugins/ShopKeeperPlus/language/de.yml`, altere os valores e execute `/shopkeep reload`.
*   **Adicionar um idioma:** copie `en.yml` para `<código>.yml` (por exemplo `it.yml`), traduza os valores, defina `meta.name` (e `meta.english-name`) e execute `/shopkeep reload`. Ele aparece automaticamente em `/shopkeep lang` e no autocompletar.

Regras para tradutores:
*   As cores usam `&` (por exemplo `&a` verde, `&c` vermelho, `&7` cinza).
*   Marcadores como `{name}`, `{page}` ou `{amount}` são substituídos pelo plugin. Mantenha-os exatamente como estão.
*   Mantenha cada valor entre `"aspas duplas"`.

---

## Como usar

### Para administradores (criar uma loja)
1. Fique onde você quer o lojista.
2. Digite `/shopkeep` para um aldeão ou `/shopkeep type <entity>` para qualquer outro mob (por exemplo `/shopkeep type iron_golem`).
3. Faça **Shift + clique direito** no lojista para abrir o editor.
4. Coloque o **item recebido** na linha superior.
5. Coloque o **primeiro item necessário** na linha inferior e, opcionalmente, um **segundo item necessário** na linha do meio.
6. Feche o editor para salvar. Use as setas para adicionar mais trocas em outras páginas.
7. Opcional: altere o equipamento, o nome, o modo bebê ou as opções de aldeão com os botões do editor.

### Para jogadores (negociar)
1. Clique com o **botão direito** no lojista para abrir a loja.
2. Navegue pelas trocas (use as setas para mudar de página).
3. Clique em uma troca que você pode pagar para abrir a tela de confirmação.
4. Clique em **Comprar**. Clique de novo para comprar mais.
5. Quer outro idioma? Execute `/shopkeep lang <código>` (ou `/shopkeep lang auto`).

---

## Configuração

O plugin não precisa de configuração manual. Todos os dados são gerados e gerenciados automaticamente:

*   `plugins/ShopKeeperPlus/shopdata/` - o arquivo `.yml` de cada lojista.
*   `plugins/ShopKeeperPlus/language/` - os arquivos de tradução (`en.yml`, `de.yml`, ...). Editáveis.
*   `plugins/ShopKeeperPlus/playerlang.yml` - idiomas escolhidos manualmente com `/shopkeep lang`.
*   Trocas, equipamento e itens são serializados em Base64 para preservar todos os dados NBT/DataComponent.
