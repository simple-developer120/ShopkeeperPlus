# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | **Deutsch** | [Español](README.es.md) | [Français](README.fr.md) | [Português (Brasil)](README.pt_BR.md) | [Türkçe](README.tr.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

**Mach jeden Mob zu einem vollständig anpassbaren Shop.** Dorfbewohner, Fahrende Händler, Zombie-Dorfbewohner, Zombies, Creeper, Kühe, Eisengolems, Schweine ... jeder lebende Mob, den man spawnen kann, kann deine Items verkaufen. Jeder Shopkeeper hat eigene, unbegrenzte Angebote, Ausrüstung, Namen und Aussehen und ist nicht an das Vanilla-Händlersystem gebunden. Alles, was Spieler sehen, ist in **11 Sprachen übersetzt** und passt sich der Client-Sprache jedes Spielers an.

**[Auf Modrinth herunterladen](https://modrinth.com/plugin/shopkeeperplus)**: Danke an alle für fast 2000 Downloads im ersten Monat!

## Kompatibilität

*   **Plattform:** PaperMC (und Forks wie Purpur / Pufferfish)
*   **Minecraft-Version:** 1.20.5+ bis 26.3+
*   **Java-Version:** Java 21 oder höher (Java 25 empfohlen für Paper 26.1+)

---

## Funktionen

### 1. Shops aus jedem Mob
*   **Jeder lebende Mob kann Shopkeeper sein:** `/shopkeep type <entity>` akzeptiert jede spawnbare lebende Entität (z. B. `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Mob jederzeit wechseln:** `/shopkeep changetype <name> <type>` tauscht den Mob aus, behält aber alle Angebote, die Ausrüstung und die Einstellungen.
*   **Sichere Shopkeeper:** KI deaktiviert, unverwundbar, still, keine Kollision, keine Drops, und sie despawnen nie.
*   **Baby-Modus für jeden Mob, der eine Babyform hat:** Anders als in Vanilla-Minecraft können Babys handeln!
*   **Extras für Dorfbewohner:** Abzeichenfarbe (Stufe 1-5), Beruf und Biom (Dorfbewohner-Typ) ändern. Zombie-Dorfbewohner können den Beruf wechseln.
*   **Ausrüstungs-Editor:** Gib jedem Shopkeeper Rüstung, Waffen oder Items in den Slots Kopf, Brust, Beine, Füße, Haupthand und Nebenhand.
*   **Eigene Namen:** Shopkeeper mit Farbcodes (`&`) umbenennen. Der Name bleibt versteckt, bis man den Shopkeeper ansieht.
*   **Blick zum Spieler:** Shopkeeper drehen sich sanft zum nächsten Spieler im Umkreis von 8 Blöcken (Spieler im Vanish oder unsichtbare Spieler werden ignoriert).
*   **WorldGuard-freundlich:** Shopkeeper spawnen auch in Regionen mit `mob-spawning: deny`.

### 2. Erweiterter Angebots-Editor
*   Öffne den Editor mit **Shift + Rechtsklick** auf einen Shopkeeper.
*   **9 Angebote pro Seite**, bis zu **20 Seiten** (180 eigene Angebote pro Shop).
*   **Einfaches vertikales Layout**, ein Angebot pro Spalte:

    | Editor-Reihe | Slots | Item |
    | :--- | :--- | :--- |
    | Obere Reihe | 0-8 | **Erhaltenes Item** (was der Spieler bekommt) |
    | Mittlere Reihe | 9-17 | **Zweites benötigtes Item** (optional) |
    | Untere Reihe | 18-26 | **Erstes benötigtes Item** |

*   Items „springen" beim Speichern nie in einen anderen Slot. Angebote werden beim Schließen des Editors oder beim Seitenwechsel gespeichert.
*   **Exakter Item-Vergleich:** Items werden als vollständige Base64-Daten gespeichert und verglichen. Lore, Verzauberungen, Namen und alle anderen Datenkomponenten müssen exakt übereinstimmen.
*   **Editor-Buttons:** Ausrüstung, Umbenennen, Offen/Geschlossen-Schalter (grünes/rotes Banner), Shopkeeper verschieben, Löschen, Baby-Modus und die Dorfbewohner-Optionen.

### 3. Eigene Shop-GUI
*   Eine selbst gebaute GUI ohne die Grenzen des Vanilla-Händlerbildschirms: **unbegrenzte Nutzungen** für jedes Angebot.
*   **Angebotsliste:** bis zu 18 Angebote pro Seite mit Buttons für vorherige/nächste Seite.
*   **Bestätigungsbildschirm:** Klicke auf ein Angebot, das du dir leisten kannst, um einen kleinen Bildschirm mit dem Namen des Shopkeepers als Titel zu öffnen:

    `Zurück | Glas | Item 1 | Glas | Item 2 | Pfeil | Kaufen`

    Er zeigt die benötigten Items und wie viele du besitzt. Klicke auf **Kaufen**, um zu kaufen. Kannst du dir dasselbe Angebot noch einmal leisten, bleibst du auf dem Bildschirm und kannst wiederholt kaufen. Sonst kehrst du zur Angebotsliste zurück.
*   Fehlen dir benötigte Items, sagt der Shopkeeper „Nein" und der Bestätigungsbildschirm öffnet sich nicht.
*   **Nichts wird in der GUI festgehalten.** Deine Items werden erst genommen, wenn du auf Kaufen klickst, und dein Inventar wird direkt vor Abschluss des Handels erneut geprüft.

### 4. Exploit-Schutz
*   **Items aus der Shop-GUI können nicht herausgenommen werden**, mit keinem Klicktyp: Shift-Klick, Ziehen, Doppelklick, Zahlentasten, Kreativ-Mittelklick und Kreativ-Inventarpakete.
*   **Geschützt gegen Spam-Klicks** und „Fast Use"-Cheats: Wiederholtes Öffnen des Shops kann die GUI nicht entsperren.
*   Reine GUI-Items sind markiert und werden **automatisch entfernt**, falls sie je in einem Inventar, auf dem Boden oder auf dem Cursor landen. Das bereinigt auch Items, die in älteren Versionen entkommen sind.
*   Die Editor- und Ausrüstungs-GUIs sind gegen dieselben Tricks geschützt.

### 5. Mehrsprachigkeit
*   **11 Sprachen** sind enthalten: Englisch, Vereinfachtes Chinesisch, Traditionelles Chinesisch, Russisch, Deutsch, Spanisch, Französisch, Brasilianisches Portugiesisch, Türkisch, Japanisch und Koreanisch.
*   **Auto-Modus (Standard):** Jeder Spieler sieht das Plugin in der Sprache seines Minecraft-Clients. Die Konsole nutzt die Systemsprache des Servers. Nicht unterstützte Sprachen fallen auf Englisch zurück.
*   **Manueller Modus:** Spieler wählen mit `/shopkeep lang <code>` eine Sprache und kehren mit `/shopkeep lang auto` zur automatischen Erkennung zurück. Die Wahl bleibt über Neustarts hinweg erhalten.
*   **Alles ist übersetzt:** Chatnachrichten, GUI-Titel, Button-Namen und Lore, Befehlshilfe und das Wort zum Abbrechen einer Umbenennung.
*   **Leicht erweiterbar:** Die Übersetzungsdateien sind einfache YAML-Dateien in `plugins/ShopKeeperPlus/language/`. Bearbeite sie oder füge eine eigene Sprache hinzu, ohne Code anzufassen (siehe [Sprachen](#sprachen)).

### 6. Daten & Zuverlässigkeit
*   **YAML-Speicherung:** Jeder Shopkeeper wird in `plugins/ShopKeeperPlus/shopdata/<zufälliger_name>.yml` gespeichert.
*   **Auto-Respawn:** Fehlende Shopkeeper werden nach einem Neustart oder Plugin-Reload an ihren gespeicherten Positionen neu gespawnt (und alle 30 Sekunden geprüft).
*   **Waisen-Bereinigung:** Übrig gebliebene doppelte Entitäten werden beim Laden von Chunks automatisch entfernt.
*   **Offen/Geschlossen-Status:** Deaktiviere Angebote eines Shopkeepers vorübergehend mit dem Banner im Editor.
*   **Anonyme Statistiken:** Das Plugin nutzt [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260). Es werden keine personenbezogenen Daten oder Shop-Inhalte gesendet. Serverbetreiber können in `plugins/bStats/config.yml` widersprechen.

---

## Befehle

| Befehl | Beschreibung |
| :--- | :--- |
| `/shopkeep` | Spawnt einen Standard-Dorfbewohner-Shopkeeper an deiner Position. |
| `/shopkeep type <entity>` | Spawnt einen Shopkeeper aus einem beliebigen lebenden Mob (z. B. `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Löscht den Shopkeeper und entfernt seine YAML-Datei. |
| `/shopkeep movehere <name>` | Verschiebt den Shopkeeper an deine aktuelle Position. |
| `/shopkeep tp <name>` | Teleportiert dich zum Shopkeeper. |
| `/shopkeep rename <name> <neuerName>` | Benennt den Shopkeeper und seine YAML-Datei um. Unterstützt Farbcodes (`&`). |
| `/shopkeep changetype <name> <type>` | Ändert den Mob eines bestehenden Shopkeepers und spawnt ihn neu. Die Angebote bleiben erhalten. |
| `/shopkeep lang [Auto\|<Sprache>]` | Ändert **deine** Sprache (z. B. `de`, `ru`, `zh_CN`, `zh_TW`) oder wechselt zurück zu `Auto`. Ohne Argument zeigt es deine aktuelle und die verfügbaren Sprachen. Standardmäßig für alle verfügbar. |
| `/shopkeep reload` | Lädt das Plugin neu, inklusive aller Sprachdateien. |

Aliase: `/sok`, `/shopk`

---

## Berechtigungen

| Berechtigung | Standard | Beschreibung |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Zugriff auf den Befehl `/shopkeep` und alle Unterbefehle außer `lang`. |
| `shopkeeperplus.editor` | `op` | Zugriff auf die Editor-GUI per **Shift + Rechtsklick**. |
| `shopkeeperplus.lang` | `true` | Zugriff auf `/shopkeep lang` (eigene Sprache ändern). |

---

## Sprachen

| Code | Sprache |
| :--- | :--- |
| `en` | English (Standard / Fallback) |
| `zh_CN` | 简体中文 (Chinesisch, vereinfacht) |
| `zh_TW` | 繁體中文 (Chinesisch, traditionell) |
| `ru` | Русский |
| `de` | Deutsch |
| `es` | Español |
| `fr` | Français |
| `pt_BR` | Português (Brasil) |
| `tr` | Türkçe |
| `ja` | 日本語 |
| `ko` | 한국어 |

`/shopkeep lang` akzeptiert auch den Sprachnamen (`Deutsch`, `German`, `chinese simplified`) und Kurzcodes (`zh` → `zh_CN`, `pt` → `pt_BR`).

### Wie die Sprache gewählt wird
1. Die Sprache, die du manuell mit `/shopkeep lang <code>` gewählt hast, falls vorhanden.
2. Sonst **Auto**: die Sprache deines Minecraft-Clients (`zh_TW`, `zh_HK` und `zh_MO` nutzen Traditionelles Chinesisch, alle anderen chinesischen Varianten Vereinfachtes).
3. Sonst Englisch.

Fehlt ein Schlüssel in einer Sprachdatei, wird automatisch auf Englisch zurückgegriffen, sodass eine unvollständige Übersetzung nie rohe Schlüssel anzeigt.

### Sprache bearbeiten oder hinzufügen
Beim ersten Start werden die mitgelieferten Übersetzungsdateien nach `plugins/ShopKeeperPlus/language/` kopiert. Vorhandene Dateien werden **nie überschrieben**, deine Änderungen sind bei Updates also sicher.

*   **Sprache bearbeiten:** Öffne z. B. `plugins/ShopKeeperPlus/language/de.yml`, ändere die Werte und führe `/shopkeep reload` aus.
*   **Sprache hinzufügen:** Kopiere `en.yml` nach `<code>.yml` (z. B. `it.yml`), übersetze die Werte, setze `meta.name` (und `meta.english-name`) und führe `/shopkeep reload` aus. Sie erscheint automatisch in `/shopkeep lang` und der Tab-Vervollständigung.

Regeln für Übersetzer:
*   Farben nutzen `&` (z. B. `&a` grün, `&c` rot, `&7` grau).
*   Platzhalter wie `{name}`, `{page}` oder `{amount}` werden vom Plugin ersetzt. Lass sie exakt so stehen.
*   Setze jeden Wert in `"doppelte Anführungszeichen"`.

---

## Anleitung

### Für Admins (Shop erstellen)
1. Stelle dich dorthin, wo der Shopkeeper stehen soll.
2. Tippe `/shopkeep` für einen Dorfbewohner oder `/shopkeep type <entity>` für einen anderen Mob (zum Beispiel `/shopkeep type iron_golem`).
3. **Shift + Rechtsklick** auf den Shopkeeper öffnet den Editor.
4. Lege das **erhaltene Item** in die obere Reihe.
5. Lege das **erste benötigte Item** in die untere Reihe und optional ein **zweites benötigtes Item** in die mittlere Reihe.
6. Schließe den Editor zum Speichern. Mit den Pfeilen fügst du auf weiteren Seiten mehr Angebote hinzu.
7. Optional: Ändere Ausrüstung, Namen, Baby-Modus oder Dorfbewohner-Optionen mit den Editor-Buttons.

### Für Spieler (Handeln)
1. **Rechtsklick** auf den Shopkeeper öffnet den Shop.
2. Durchsuche die Angebote (mit den Pfeilen wechselst du die Seite).
3. Klicke auf ein Angebot, das du dir leisten kannst, um den Bestätigungsbildschirm zu öffnen.
4. Klicke auf **Kaufen**. Klicke erneut, um mehr zu kaufen.
5. Andere Sprache gewünscht? Nutze `/shopkeep lang <code>` (oder `/shopkeep lang auto`).

---

## Konfiguration

Das Plugin braucht keine manuelle Konfiguration. Alle Daten werden automatisch erzeugt und verwaltet:

*   `plugins/ShopKeeperPlus/shopdata/` - die `.yml`-Datei jedes Shopkeepers.
*   `plugins/ShopKeeperPlus/language/` - die Übersetzungsdateien (`en.yml`, `de.yml`, ...). Bearbeitbar.
*   `plugins/ShopKeeperPlus/playerlang.yml` - manuell mit `/shopkeep lang` gewählte Sprachen.
*   Angebote, Ausrüstung und Items werden mit Base64 serialisiert, um alle NBT-/DataComponent-Daten zu erhalten.
