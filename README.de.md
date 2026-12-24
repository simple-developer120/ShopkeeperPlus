# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | **Deutsch**

Ein hochgradig anpassbares, voll ausgestattetes Händler-Plugin für PaperMC. Damit erstellst du eigene Entitäten (Dorfbewohner, Wandernde Händler, Zombie-Dorfbewohner) mit völlig freien Angeboten, Ausrüstung und Verhaltensweisen, ohne an die Beschränkungen des Vanilla-Händlersystems gebunden zu sein. Alles, was das Plugin den Spielern anzeigt, ist in **11 Sprachen** übersetzt und passt sich automatisch der Sprache jedes Spielers an.

## Kompatibilität

*   **Plattform:** PaperMC (und Forks wie Purpur / Pufferfish)
*   **Minecraft-Version:** 1.20.5+ bis 26.3+
*   **Java-Version:** Java 21 oder höher (Java 25 empfohlen für Paper 26.1+)

---

## Funktionen

### 1. Händler aus eigenen Entitäten
*   Erzeuge **Dorfbewohner**, **Wandernde Händler** oder **Zombie-Dorfbewohner** als Händler.
*   **Baby-Unterstützung:** Anders als in Vanilla-Minecraft können auch Babys handeln!
*   **Abzeichenfarbe:** Ändere die Abzeichenfarbe des Dorfbewohners (Stufe 1-5) unabhängig von seinem Beruf.
*   **Beruf & Biom:** Ändere Beruf und Biom (Dorfbewohner-Typ) des Dorfbewohners.
*   **Ausrüstungseditor:** Gib deinem Händler eigene Rüstung, Waffen oder Gegenstände für Kopf, Brust, Beine, Füße sowie Haupt- und Nebenhand.
*   **Eigene Namen:** Benenne den Händler mit Farbcodes (`&`) um. Der Name ist standardmäßig verborgen und erscheint, wenn du mit der Maus darüber fährst oder ihn ansiehst.
*   **Blick auf Spieler:** Der Händler dreht seinen Kopf flüssig zu Spielern in der Nähe (Spieler im Vanish-Modus werden ignoriert).
*   **WorldGuard-Umgehung:** Händler lassen sich auch in Regionen mit `mob-spawning: deny` erfolgreich erzeugen.

### 2. Erweiterter Angebots-Editor (GUI)
*   Öffne den Editor mit **Shift + Rechtsklick** auf einen Händler.
*   **9 Angebote pro Seite**, bis zu **20 Seiten** (180 eigene Angebote pro Shop).
*   **Vertikales Layout:** Ergebnis (oben), Preis 2 (Mitte, optional), Preis 1 (unten).
*   **DataComponent-Schutz:** Gegenstände werden per Base64-Byte-Serialisierung gespeichert und streng verglichen. Gegenstände mit abweichenden NBT-/DataComponent-Daten (z. B. anderer Beschreibung oder anderen Verzauberungen) werden abgelehnt.
*   **Kein Item-Glitching:** Leere Slots werden korrekt behandelt, Gegenstände „springen“ nicht in andere Slots.

### 3. Eigenes Shop-GUI
*   Ein selbst gebautes GUI, das die Vanilla-Händleroberfläche nachbildet, aber nicht an deren Einschränkungen gebunden ist.
*   **Auto-Befüllen:** Ein Klick auf ein Angebot verschiebt die benötigten Gegenstände automatisch aus deinem Inventar in die Preis-Slots.
*   **Schnelles Handeln:** Nach dem Kauf werden die Preis-Slots sofort aus deinem Inventar nachgefüllt, sodass du schnell hintereinander kaufen kannst.
*   **Duplikationsschutz:** Hast du nicht genug Gegenstände, wird eine graue Glasscheibe als Vorschau angezeigt und der Handel blockiert.
*   **Strikter Handel:** Ein Handel wird abgebrochen, wenn die abgegebenen Gegenstände nicht exakt den geforderten DataComponents entsprechen.

### 4. Mehrsprachigkeit
*   **11 Sprachen** sind enthalten: Englisch, Vereinfachtes Chinesisch, Traditionelles Chinesisch, Russisch, Deutsch, Spanisch, Französisch, Brasilianisches Portugiesisch, Türkisch, Japanisch und Koreanisch.
*   **Auto-Modus (Standard):** Jeder Spieler sieht das Plugin automatisch in seiner Minecraft-Client-Sprache. Die Konsole nutzt die Systemsprache des Servers. Nicht unterstützte Sprachen fallen auf Englisch zurück.
*   **Manueller Modus:** Jeder Spieler kann mit `/shopkeep lang <Code>` eine Sprache wählen und mit `/shopkeep lang auto` zur automatischen Erkennung zurückkehren. Die Auswahl bleibt über Neustarts hinweg erhalten.
*   **Alles ist übersetzt:** Chatnachrichten, GUI-Titel, Namen und Beschreibungen von Schaltflächen, die Befehlshilfe und das Wort zum Abbrechen einer Umbenennung.
*   **Leicht erweiterbar:** Die Übersetzungsdateien sind einfache YAML-Dateien in `plugins/ShopKeeperPlus/language/`. Du kannst sie bearbeiten oder eigene Sprachen hinzufügen, ohne den Code anzufassen (siehe Abschnitt „Sprachen“).

### 5. Daten & Schutz
*   **YAML-Speicherung:** Jeder Händler wird in `plugins/ShopKeeperPlus/shopdata/<zufälliger_name>.yml` gespeichert.
*   **Automatisches Respawnen:** Händler erscheinen nach einem Serverneustart oder Plugin-Reload automatisch wieder an ihren gespeicherten Orten.
*   **Waisen-Bereinigung:** Geisterentitäten werden beim Laden von Chunks automatisch entfernt.
*   **Unverwundbarkeit:** Händler sind immun gegen jeden Schaden (Feuer, Explosionen, `/kill`, `/killall`) und lassen sich nicht schieben.
*   **Geöffnet/Geschlossen-Status:** Deaktiviere den Handel einzelner Händler vorübergehend über den Schalter im Editor (grünes/rotes Banner).

---

## Befehle

| Befehl | Beschreibung |
| :--- | :--- |
| `/shopkeep` | Erzeugt einen Standard-Dorfbewohner-Händler an deiner Position. |
| `/shopkeep type <entity>` | Erzeugt einen Händler der angegebenen Entität (z. B. `wandering_trader`, `zombie_villager`). |
| `/shopkeep delete <name>` | Löscht den Händler und seine YAML-Datei. |
| `/shopkeep movehere <name>` | Verschiebt den Händler an deine aktuelle Position. |
| `/shopkeep tp <name>` | Teleportiert dich zum Händler. |
| `/shopkeep rename <name> <newName>` | Benennt den Händler und seine YAML-Datei um. Unterstützt Farbcodes (`&`). |
| `/shopkeep changetype <name> <type>` | Ändert den Entitätstyp eines bestehenden Händlers und lässt ihn neu erscheinen. |
| `/shopkeep lang [Auto\|<language>]` | Ändert **deine** Sprache (z. B. `de`, `ru`, `zh_CN`, `zh_TW`) oder wechselt zurück zu `Auto`. Ohne Argument werden deine aktuelle Sprache und die verfügbaren Sprachen angezeigt. Standardmäßig für alle verfügbar. |
| `/shopkeep reload` | Lädt das Plugin neu, einschließlich aller Sprachdateien. |

Aliase: `/sok`, `/shopk`

---

## Berechtigungen

| Berechtigung | Standard | Beschreibung |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Zugriff auf den Befehl `/shopkeep` und alle Unterbefehle außer `lang`. |
| `shopkeeperplus.editor` | `op` | Zugriff auf das Editor-GUI per **Shift + Rechtsklick**. |
| `shopkeeperplus.lang` | `true` | Zugriff auf `/shopkeep lang` (eigene Sprache ändern). |

---

## Sprachen

| Code | Sprache |
| :--- | :--- |
| `en` | English (Standard / Rückfall) |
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

`/shopkeep lang` akzeptiert auch den Sprachnamen (`Deutsch`, `German`, `chinese simplified`) und Kurzcodes (`zh` → `zh_CN`, `pt` → `pt_BR`).

### Wie die Sprache gewählt wird
1. Die Sprache, die du manuell mit `/shopkeep lang <Code>` gewählt hast, falls vorhanden.
2. Andernfalls **Auto**: deine Minecraft-Client-Sprache (`zh_TW`, `zh_HK` und `zh_MO` verwenden Traditionelles Chinesisch, alle anderen chinesischen Varianten Vereinfachtes Chinesisch).
3. Andernfalls Englisch.

Jeder in einer Sprachdatei fehlende Schlüssel fällt automatisch auf Englisch zurück, sodass eine unvollständige Übersetzung nie rohe Schlüssel anzeigt.

### Sprache bearbeiten oder hinzufügen
Die Übersetzungsdateien liegen im Quellcode unter `src/main/resources/language/*.yml`. Beim ersten Start werden sie nach `plugins/ShopKeeperPlus/language/` kopiert. Vorhandene Dateien werden **niemals überschrieben**, deine Änderungen bleiben also bei Updates erhalten.

*   **Sprache bearbeiten:** Öffne z. B. `plugins/ShopKeeperPlus/language/de.yml`, ändere die Werte und führe `/shopkeep reload` aus.
*   **Sprache hinzufügen:** Kopiere `en.yml` nach `<Code>.yml` (z. B. `it.yml`), übersetze die Werte, setze `meta.name` (und `meta.english-name`) und führe `/shopkeep reload` aus. Die Sprache erscheint automatisch in `/shopkeep lang` und in der Tab-Vervollständigung.

Regeln für Übersetzer:
*   Farben werden mit `&` angegeben (z. B. `&a` grün, `&c` rot, `&7` grau).
*   Platzhalter wie `{name}`, `{page}` oder `{amount}` werden vom Plugin ersetzt. Lass sie exakt so stehen.
*   Jeder Wert muss in `"doppelten Anführungszeichen"` stehen.

---

## Anleitung

### Für Admins (Shop erstellen)
1. Stelle dich dorthin, wo der Händler stehen soll.
2. Gib `/shopkeep` ein (oder `/shopkeep type <entity>`).
3. **Shift + Rechtsklick** auf den Händler öffnet den Editor.
4. Lege das gewünschte **Ergebnis** in den oberen Slot.
5. Lege die benötigten Gegenstände für **Preis 1** (unten) und optional **Preis 2** (Mitte) hinein.
6. Schließe das GUI, um das Angebot zu speichern.
7. Nutze den Pfeil **Nächste Seite**, um weitere Angebote hinzuzufügen.

### Für Spieler (Handeln)
1. **Rechtsklick** auf den Händler öffnet das Shop-GUI.
2. Stöbere durch die Angebote (mit den Pfeilen wechselst du die Seite).
3. Klicke auf ein Angebot, um die Preis-Gegenstände automatisch aus deinem Inventar einzufüllen.
4. Klicke auf das **Ergebnis**, um zu kaufen. Du kannst schnell hintereinander klicken und mehrfach kaufen!
5. Andere Sprache gewünscht? Führe `/shopkeep lang <Code>` aus (oder `/shopkeep lang auto`).

---

## Konfiguration

Das Plugin benötigt keine manuelle Konfiguration. Alle Daten werden automatisch erzeugt und verwaltet:

*   `plugins/ShopKeeperPlus/shopdata/` – die `.yml`-Datei jedes Händlers.
*   `plugins/ShopKeeperPlus/language/` – die Übersetzungsdateien (`en.yml`, `de.yml`, ...). Frei editierbar.
*   `plugins/ShopKeeperPlus/playerlang.yml` – mit `/shopkeep lang` manuell gewählte Sprachen.
*   Angebote, Ausrüstung und Gegenstände werden per Base64 serialisiert, damit alle NBT-/DataComponent-Daten erhalten bleiben.
