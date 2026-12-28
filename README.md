# ShopKeeperPlus

**English** | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Français](README.fr.md) | [Português (Brasil)](README.pt_BR.md) | [Türkçe](README.tr.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

**Turn any mob into a fully custom shop.** Villagers, Wandering Traders, Zombie Villagers, Zombies, Creepers, Cows, Iron Golems, Pigs... if it is a living mob you can spawn, it can sell your items. Every shopkeeper has its own unlimited trades, equipment, name and look, and is not limited by the vanilla merchant system. Everything players see is **translated into 11 languages** and adapts to each player's client language.

**[Download it on Modrinth](https://modrinth.com/plugin/shopkeeperplus)**: thank you all for nearly 2,000 downloads in the first month!

## Compatibility

*   **Platform:** PaperMC (and forks such as Purpur / Pufferfish)
*   **Minecraft Version:** 1.20.5+ up to 26.3+
*   **Java Version:** Java 21 or higher (Java 25 recommended for Paper 26.1+)

---

## Features

### 1. Shops from Any Mob
*   **Any living mob can be a shopkeeper:** `/shopkeep type <entity>` accepts every spawnable living entity (e.g. `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Switch the mob any time:** `/shopkeep changetype <name> <type>` swaps the mob but keeps all trades, equipment and settings.
*   **Safe shopkeepers:** AI disabled, invulnerable, silent, no collision, no drops, and they never despawn.
*   **Baby mode for every mob that has one:** unlike vanilla Minecraft, babies can trade!
*   **Villager extras:** change the badge color (Level 1-5), profession and biome (Villager Type). Zombie Villagers can change profession.
*   **Equipment editor:** give any shopkeeper armor, weapons or items in the head, chest, legs, feet, main-hand and off-hand slots.
*   **Custom names:** rename shopkeepers with color codes (`&`). The name stays hidden until you look at the shopkeeper.
*   **Look at player:** shopkeepers smoothly turn toward the nearest player within 8 blocks (vanished or invisible players are ignored).
*   **WorldGuard friendly:** shopkeepers spawn even in regions with `mob-spawning: deny`.

### 2. Advanced Trade Editor
*   Open the editor with **Shift + Right-Click** on a shopkeeper.
*   **9 trades per page**, up to **20 pages** (180 custom trades per shop).
*   **Simple vertical layout**, one trade per column:

    | Editor row | Slots | Item |
    | :--- | :--- | :--- |
    | Top row | 0-8 | **Received item** (what the player gets) |
    | Middle row | 9-17 | **Second required item** (optional) |
    | Bottom row | 18-26 | **First required item** |

*   Items never "jump" to another slot when you save. Trades are saved when you close the editor or change page.
*   **Exact item matching:** items are stored and compared as full Base64 data, so lore, enchantments, names and all other data components must match exactly.
*   **Editor buttons:** equipment, rename, open/closed toggle (green/red banner), move the shopkeeper, delete, baby mode and the villager options.

### 3. Custom Shop GUI
*   A custom-built GUI without the limits of the vanilla merchant screen: **unlimited uses** for every trade.
*   **Trade list:** up to 18 trades per page with previous/next page buttons.
*   **Confirm screen:** click a trade you can afford to open a small screen titled with the shopkeeper's name:

    `Back | glass | Item 1 | glass | Item 2 | arrow | Buy`

    It shows the required items and how many you own. Click **Buy** to purchase. If you can afford the same trade again you stay on the screen, so you can buy repeatedly. Otherwise you return to the trade list.
*   If you do not have all required items, the shopkeeper says "no" and the confirm screen does not open.
*   **Nothing is held inside the GUI.** Your items are only taken at the moment you press Buy, and your inventory is checked again right before the trade completes.

### 4. Exploit Protection
*   **Shop GUI items cannot be taken out**, with any click type: shift-click, drag, double-click, number keys, creative middle-click and creative inventory packets.
*   **Protected against spam clicking** and "fast use" style cheats: re-opening the shop repeatedly cannot unlock the GUI.
*   GUI-only items are tagged and **removed automatically** if they ever end up in an inventory, on the ground or on the cursor. This also cleans up items that leaked on older versions.
*   The editor and equipment GUIs are protected against the same tricks.

### 5. Multi-Language Support
*   **11 languages** are included: English, Simplified Chinese, Traditional Chinese, Russian, German, Spanish, French, Brazilian Portuguese, Turkish, Japanese and Korean.
*   **Auto mode (default):** each player sees the plugin in their Minecraft client language. The console uses the server's system language. Unsupported languages fall back to English.
*   **Manual mode:** players pick a language with `/shopkeep lang <code>` and return to automatic detection with `/shopkeep lang auto`. The choice is remembered across restarts.
*   **Everything is translated:** chat messages, GUI titles, button names and lore, command help, and the word used to cancel a rename.
*   **Easy to extend:** translation files are plain YAML in `plugins/ShopKeeperPlus/language/`. Edit them or add your own language without touching any code (see [Languages](#languages)).

### 6. Data & Reliability
*   **YAML storage:** every shopkeeper is saved in `plugins/ShopKeeperPlus/shopdata/<random_name>.yml`.
*   **Auto-respawn:** missing shopkeepers are respawned at their saved locations after a restart or plugin reload (and checked every 30 seconds).
*   **Orphan cleanup:** leftover duplicate entities are removed automatically when chunks load.
*   **Open/Closed status:** temporarily disable trades for a shopkeeper with the banner in the editor.
*   **Anonymous metrics:** the plugin uses [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260). No personal data or shop contents are sent. Server owners can opt out in `plugins/bStats/config.yml`.

---

## Commands

| Command | Description |
| :--- | :--- |
| `/shopkeep` | Spawns a default Villager shopkeeper at your location. |
| `/shopkeep type <entity>` | Spawns a shopkeeper of any living mob (e.g. `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Deletes the shopkeeper and removes its YAML file. |
| `/shopkeep movehere <name>` | Moves the shopkeeper to your current location. |
| `/shopkeep tp <name>` | Teleports you to the shopkeeper's location. |
| `/shopkeep rename <name> <newName>` | Renames the shopkeeper and its YAML file. Supports color codes (`&`). |
| `/shopkeep changetype <name> <type>` | Changes the mob of an existing shopkeeper and respawns it. Trades are kept. |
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
On first start the bundled translation files are copied to `plugins/ShopKeeperPlus/language/`. Existing files are **never overwritten**, so your edits are safe across updates.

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
2. Type `/shopkeep` for a Villager, or `/shopkeep type <entity>` for any other mob (for example `/shopkeep type iron_golem`).
3. **Shift + Right-Click** the shopkeeper to open the Editor.
4. Put the **received item** in the top row.
5. Put the **first required item** in the bottom row and, optionally, a **second required item** in the middle row.
6. Close the editor to save. Use the arrows to add more trades on other pages.
7. Optional: change the equipment, name, baby mode or villager options with the editor buttons.

### For Players (Trading)
1. **Right-Click** the shopkeeper to open the shop.
2. Browse the trades (use the arrows to change pages).
3. Click a trade you can afford to open the confirm screen.
4. Click **Buy**. Click again to buy more.
5. Want a different language? Run `/shopkeep lang <code>` (or `/shopkeep lang auto`).

---

## Configuration

The plugin needs no manual configuration. All data is generated and managed automatically:

*   `plugins/ShopKeeperPlus/shopdata/` - the `.yml` file of each shopkeeper.
*   `plugins/ShopKeeperPlus/language/` - the translation files (`en.yml`, `de.yml`, ...). Editable.
*   `plugins/ShopKeeperPlus/playerlang.yml` - languages chosen manually with `/shopkeep lang`.
*   Trades, equipment and items are serialized with Base64 to preserve all NBT/DataComponent data.
