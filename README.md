# ShopKeeperPlus

**English** | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md)

A highly customizable, fully featured shopkeeper plugin for PaperMC. It lets you create custom entities (Villagers, Wandering Traders, Zombie Villagers) with completely custom trades, equipment and behaviors, without being limited by the vanilla Minecraft merchant system. Everything the plugin shows to players is **translated into 11 languages** and automatically adapts to each player's language.

## Compatibility

*   **Platform:** PaperMC (and forks such as Purpur / Pufferfish)
*   **Minecraft Version:** 1.20.5+ up to 26.3+
*   **Java Version:** Java 21 or higher (Java 25 recommended for Paper 26.1+)

---

## Features

### 1. Custom Entity Shopkeepers
*   Spawn **Villagers**, **Wandering Traders** or **Zombie Villagers** as shopkeepers.
*   **Baby support:** unlike vanilla Minecraft, babies can trade!
*   **Badge color:** change the Villager's badge color (Level 1-5) independently of its profession.
*   **Profession & biome:** change the Villager's profession and biome (Villager Type).
*   **Equipment editor:** give your shopkeeper custom armor, weapons or items in the head, chest, legs, feet, main-hand and off-hand slots.
*   **Custom names:** rename the shopkeeper using color codes (`&`). The name is hidden by default and appears when you hover over or look at the shopkeeper.
*   **Look at player:** the shopkeeper smoothly turns its head toward nearby players (players in Vanish mode are ignored).
*   **WorldGuard bypass:** shopkeepers spawn successfully even in regions with `mob-spawning: deny`.

### 2. Advanced Trade Editor GUI
*   Open the editor with **Shift + Right-Click** on a shopkeeper.
*   **9 trades per page**, up to **20 pages** (180 custom trades per shop).
*   **Vertical layout:** Result (top), Cost 2 (middle, optional), Cost 1 (bottom).
*   **DataComponent protection:** items are saved and strictly compared using Base64 byte serialization. Items with mismatched NBT/DataComponents (e.g. different lore or enchantments) are rejected.
*   **No item glitching:** empty slots are handled correctly, so items never "jump" to other slots.

### 3. Custom Shop GUI
*   A custom-built GUI that mimics the vanilla merchant GUI without its restrictions.
*   **Auto-fill:** clicking a trade automatically moves the required items from your inventory into the cost slots.
*   **Fast trade:** buying an item instantly refills the cost slots from your inventory, allowing rapid consecutive purchases.
*   **Anti-duplication:** if you don't have enough items, a gray glass pane preview is shown and trading is blocked.
*   **Strict trading:** a trade is cancelled if the provided items do not exactly match the required DataComponents.

### 4. Multi-Language Support
*   **11 languages** are included: English, Simplified Chinese, Traditional Chinese, Russian, German, Spanish, French, Brazilian Portuguese, Turkish, Japanese and Korean.
*   **Auto mode (default):** each player automatically sees the plugin in their Minecraft client language. The console uses the server's system language. Unsupported languages fall back to English.
*   **Manual mode:** any player can pick a language with `/shopkeep lang <code>` and return to automatic detection with `/shopkeep lang auto`. The choice is remembered across restarts.
*   **Everything is translated:** chat messages, GUI titles, button names and lore, command help, and the word used to cancel a rename.
*   **Easy to extend:** translation files are plain YAML in `plugins/ShopKeeperPlus/language/`. You can edit them or add your own language without touching the code (see [Languages](#languages)).

### 5. Data & Protection
*   **YAML storage:** every shopkeeper is saved in `plugins/ShopKeeperPlus/shopdata/<random_name>.yml`.
*   **Auto-respawn:** shopkeepers automatically respawn at their saved locations after a server restart or plugin reload.
*   **Orphan cleanup:** ghost entities are removed automatically on chunk load.
*   **Invulnerability:** shopkeepers are immune to all damage (fire, explosions, `/kill`, `/killall`) and cannot be pushed.
*   **Open/Closed status:** temporarily disable trades for a shopkeeper with the toggle in the editor (green/red banner).

---

## Commands

| Command | Description |
| :--- | :--- |
| `/shopkeep` | Spawns a default Villager shopkeeper at your location. |
| `/shopkeep type <entity>` | Spawns a specific entity shopkeeper (e.g. `wandering_trader`, `zombie_villager`). |
| `/shopkeep delete <name>` | Deletes the shopkeeper and removes its YAML file. |
| `/shopkeep movehere <name>` | Moves the shopkeeper to your current location. |
| `/shopkeep tp <name>` | Teleports you to the shopkeeper's location. |
| `/shopkeep rename <name> <newName>` | Renames the shopkeeper and its YAML file. Supports color codes (`&`). |
| `/shopkeep changetype <name> <type>` | Changes the entity type of an existing shopkeeper and respawns it. |
| `/shopkeep lang [Auto\|<language>]` | Changes **your** language (e.g. `de`, `ru`, `zh_CN`, `zh_TW`) or switches back to `Auto`. Without an argument it shows your current language and the available ones. Available to everyone by default. |
| `/shopkeep reload` | Reloads the plugin, including all language files. |

Aliases: `/sok`, `/shopk`

---

## Permissions

| Permission | Default | Description |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Access to the `/shopkeep` command and all its sub-commands except `lang`. |
| `shopkeeperplus.editor` | `op` | Access to the Editor GUI via **Shift + Right-Click**. |
| `shopkeeperplus.lang` | `true` | Access to `/shopkeep lang` (change your own language). |

---

## Languages

| Code | Language |
| :--- | :--- |
| `en` | English (default / fallback) |
| `zh_CN` | 简体中文 (Chinese, Simplified) |
| `zh_TW` | 繁體中文 (Chinese, Traditional) |
| `ru` | Русский |
| `de` | Deutsch |
| `es` | Español |
| `fr` | Français |
| `pt_BR` | Português (Brasil) |
| `tr` | Türkçe |
| `ja` | 日本語 |
| `ko` | 한국어 |

`/shopkeep lang` also accepts the language name (`Deutsch`, `German`, `chinese simplified`) and short codes (`zh` → `zh_CN`, `pt` → `pt_BR`).

### How the language is chosen
1. The language you picked manually with `/shopkeep lang <code>`, if any.
2. Otherwise **Auto**: your Minecraft client language (`zh_TW`, `zh_HK` and `zh_MO` use Traditional Chinese, all other Chinese variants use Simplified).
3. Otherwise English.

Any key missing from a language file automatically falls back to English, so a partial translation never shows raw keys.

### Editing or adding a language
The translation files live in `src/main/resources/language/*.yml` in the source code. On first start they are copied to `plugins/ShopKeeperPlus/language/`. Existing files are **never overwritten**, so your edits are safe across updates.

*   **Edit a language:** open e.g. `plugins/ShopKeeperPlus/language/de.yml`, change the values, then run `/shopkeep reload`.
*   **Add a language:** copy `en.yml` to `<code>.yml` (e.g. `it.yml`), translate the values, set `meta.name` (and `meta.english-name`), then run `/shopkeep reload`. It appears automatically in `/shopkeep lang` and tab-completion.

Rules for translators:
*   Colors use `&` (e.g. `&a` green, `&c` red, `&7` gray).
*   Placeholders such as `{name}`, `{page}` or `{amount}` are replaced by the plugin. Keep them exactly as written.
*   Keep every value inside `"double quotes"`.

---

## How to Use

### For Admins (Creating a Shop)
1. Stand where you want the shopkeeper.
2. Type `/shopkeep` (or `/shopkeep type <entity>`).
3. **Shift + Right-Click** the shopkeeper to open the Editor.
4. Place the desired **Result** in the top slot.
5. Place the required **Cost 1** (bottom) and optional **Cost 2** (middle) items.
6. Close the GUI to save the trade.
7. Use the **Next Page** arrow to add more trades.

### For Players (Trading)
1. **Right-Click** the shopkeeper to open the Shop GUI.
2. Browse the trades (use the arrows to change pages).
3. Click a trade to auto-fill the cost items from your inventory.
4. Click the **Result** item to buy. You can click rapidly to buy multiple times!
5. Want a different language? Run `/shopkeep lang <code>` (or `/shopkeep lang auto`).

---

## Configuration

The plugin needs no manual configuration. All data is generated and managed automatically:

*   `plugins/ShopKeeperPlus/shopdata/` - the `.yml` file of each shopkeeper.
*   `plugins/ShopKeeperPlus/language/` - the translation files (`en.yml`, `de.yml`, ...). Editable.
*   `plugins/ShopKeeperPlus/playerlang.yml` - languages chosen manually with `/shopkeep lang`.
*   Trades, equipment and items are serialized with Base64 to preserve all NBT/DataComponent data.
