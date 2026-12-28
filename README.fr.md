# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md) | [Español](README.es.md) | **Français** | [Português (Brasil)](README.pt_BR.md) | [Türkçe](README.tr.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

**Transformez n'importe quel mob en boutique entièrement personnalisée.** Villageois, Marchands ambulants, Villageois zombies, Zombies, Creepers, Vaches, Golems de fer, Cochons... tout mob vivant que l'on peut faire apparaître peut vendre vos objets. Chaque marchand a ses propres échanges illimités, son équipement, son nom et son apparence, sans les limites du système de marchands vanilla. Tout ce que voient les joueurs est **traduit en 11 langues** et s'adapte à la langue du client de chaque joueur.

**[Télécharger sur Modrinth](https://modrinth.com/plugin/shopkeeperplus)** : merci à tous pour près de 2000 téléchargements en un mois !

## Compatibilité

*   **Plateforme:** PaperMC (et forks comme Purpur / Pufferfish)
*   **Version de Minecraft:** de 1.20.5+ à 26.3+
*   **Version de Java:** Java 21 ou supérieur (Java 25 recommandé pour Paper 26.1+)

---

## Fonctionnalités

### 1. Des boutiques avec n'importe quel mob
*   **Tout mob vivant peut être marchand :** `/shopkeep type <entity>` accepte toute entité vivante pouvant apparaître (par ex. `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Changez de mob à tout moment :** `/shopkeep changetype <name> <type>` remplace le mob en conservant tous les échanges, l'équipement et les réglages.
*   **Marchands sécurisés :** IA désactivée, invulnérables, silencieux, sans collision, sans butin, et ils ne disparaissent jamais.
*   **Mode bébé pour tous les mobs qui en ont un :** contrairement à vanilla, les bébés peuvent commercer !
*   **Options pour les villageois :** changez la couleur du badge (niveaux 1-5), la profession et le biome (type de villageois). Les villageois zombies peuvent changer de profession.
*   **Éditeur d'équipement :** donnez à n'importe quel marchand une armure, des armes ou des objets dans les emplacements tête, torse, jambes, pieds, main principale et main secondaire.
*   **Noms personnalisés :** renommez les marchands avec des codes couleur (`&`). Le nom reste caché tant que vous ne regardez pas le marchand.
*   **Regard vers le joueur :** les marchands se tournent en douceur vers le joueur le plus proche dans un rayon de 8 blocs (les joueurs en vanish ou invisibles sont ignorés).
*   **Compatible WorldGuard :** les marchands apparaissent même dans les régions avec `mob-spawning: deny`.

### 2. Éditeur d'échanges avancé
*   Ouvrez l'éditeur avec **Shift + clic droit** sur un marchand.
*   **9 échanges par page**, jusqu'à **20 pages** (180 échanges personnalisés par boutique).
*   **Disposition verticale simple**, un échange par colonne :

    | Ligne de l'éditeur | Emplacements | Objet |
    | :--- | :--- | :--- |
    | Ligne du haut | 0-8 | **Objet reçu** (ce que le joueur obtient) |
    | Ligne du milieu | 9-17 | **Deuxième objet requis** (facultatif) |
    | Ligne du bas | 18-26 | **Premier objet requis** |

*   Les objets ne « sautent » jamais vers un autre emplacement à l'enregistrement. Les échanges sont enregistrés à la fermeture de l'éditeur ou au changement de page.
*   **Correspondance exacte des objets :** les objets sont stockés et comparés sous forme de données Base64 complètes ; la description, les enchantements, les noms et tous les autres composants de données doivent donc correspondre exactement.
*   **Boutons de l'éditeur :** équipement, renommer, interrupteur ouvert/fermé (bannière verte/rouge), déplacer le marchand, supprimer, mode bébé et options de villageois.

### 3. Interface de boutique personnalisée
*   Une interface sur mesure, sans les limites de l'écran de commerce vanilla : **utilisations illimitées** pour chaque échange.
*   **Liste des échanges :** jusqu'à 18 échanges par page, avec des boutons page précédente/suivante.
*   **Écran de confirmation :** cliquez sur un échange que vous pouvez payer pour ouvrir un petit écran ayant pour titre le nom du marchand :

    `Retour | verre | Objet 1 | verre | Objet 2 | flèche | Acheter`

    Il affiche les objets requis et combien vous en possédez. Cliquez sur **Acheter** pour acheter. Si vous pouvez payer le même échange une nouvelle fois, vous restez sur l'écran et pouvez acheter à répétition. Sinon, vous revenez à la liste des échanges.
*   Si vous n'avez pas tous les objets requis, le marchand répond « non » et l'écran de confirmation ne s'ouvre pas.
*   **Rien n'est conservé dans l'interface.** Vos objets ne sont prélevés qu'au moment où vous cliquez sur Acheter, et votre inventaire est revérifié juste avant la fin de l'échange.

### 4. Protection contre les exploits
*   **Les objets de l'interface de boutique ne peuvent pas être sortis**, quel que soit le type de clic : Shift-clic, glisser, double-clic, touches numériques, clic central en créatif et paquets d'inventaire créatif.
*   **Protégé contre le spam de clics** et les triches de type « fast use » : rouvrir la boutique en boucle ne peut pas déverrouiller l'interface.
*   Les objets réservés à l'interface sont marqués et **supprimés automatiquement** s'ils se retrouvent dans un inventaire, au sol ou sur le curseur. Cela nettoie aussi les objets qui avaient fuité dans les anciennes versions.
*   Les interfaces de l'éditeur et de l'équipement sont protégées contre les mêmes astuces.

### 5. Prise en charge multilingue
*   **11 langues** sont incluses : anglais, chinois simplifié, chinois traditionnel, russe, allemand, espagnol, français, portugais brésilien, turc, japonais et coréen.
*   **Mode automatique (par défaut) :** chaque joueur voit le plugin dans la langue de son client Minecraft. La console utilise la langue système du serveur. Les langues non prises en charge reviennent à l'anglais.
*   **Mode manuel :** les joueurs choisissent une langue avec `/shopkeep lang <code>` et reviennent à la détection automatique avec `/shopkeep lang auto`. Le choix est conservé après les redémarrages.
*   **Tout est traduit :** messages de chat, titres d'interfaces, noms et descriptions des boutons, aide des commandes et le mot servant à annuler un renommage.
*   **Facile à étendre :** les fichiers de traduction sont de simples fichiers YAML dans `plugins/ShopKeeperPlus/language/`. Modifiez-les ou ajoutez votre propre langue sans toucher au code (voir la section Langues ci-dessous).

### 6. Données et fiabilité
*   **Stockage YAML :** chaque marchand est enregistré dans `plugins/ShopKeeperPlus/shopdata/<nom_aléatoire>.yml`.
*   **Réapparition automatique :** les marchands manquants réapparaissent à leur position enregistrée après un redémarrage ou un rechargement du plugin (et sont vérifiés toutes les 30 secondes).
*   **Nettoyage des orphelins :** les entités en double restantes sont supprimées automatiquement au chargement des chunks.
*   **Statut ouvert/fermé :** désactivez temporairement les échanges d'un marchand avec la bannière de l'éditeur.
*   **Statistiques anonymes :** le plugin utilise [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260). Aucune donnée personnelle ni contenu de boutique n'est envoyé. Les propriétaires de serveur peuvent s'y opposer dans `plugins/bStats/config.yml`.

---

## Commandes

| Commande | Description |
| :--- | :--- |
| `/shopkeep` | Fait apparaître un marchand villageois par défaut à votre position. |
| `/shopkeep type <entity>` | Fait apparaître un marchand de n'importe quel mob vivant (par ex. `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Supprime le marchand et son fichier YAML. |
| `/shopkeep movehere <name>` | Déplace le marchand à votre position actuelle. |
| `/shopkeep tp <name>` | Vous téléporte à la position du marchand. |
| `/shopkeep rename <name> <newName>` | Renomme le marchand et son fichier YAML. Prend en charge les codes couleur (`&`). |
| `/shopkeep changetype <name> <type>` | Change le mob d'un marchand existant et le fait réapparaître. Les échanges sont conservés. |
| `/shopkeep lang [Auto\|<language>]` | Change **votre** langue (par ex. `de`, `ru`, `zh_CN`, `zh_TW`) ou revient à `Auto`. Sans argument, affiche votre langue actuelle et celles disponibles. Accessible à tous par défaut. |
| `/shopkeep reload` | Recharge le plugin, y compris tous les fichiers de langue. |

Alias: `/sok`, `/shopk`

---

## Permissions

| Permission | Par défaut | Description |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Accès à la commande `/shopkeep` et à toutes ses sous-commandes sauf `lang`. |
| `shopkeeperplus.editor` | `op` | Accès à l'interface de l'éditeur via **Shift + clic droit**. |
| `shopkeeperplus.lang` | `true` | Accès à `/shopkeep lang` (changer votre propre langue). |

---

## Langues

| Code | Langue |
| :--- | :--- |
| `en` | English (par défaut / repli) |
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

`/shopkeep lang` accepte aussi le nom de la langue (`Deutsch`, `German`, `chinese simplified`) et des codes courts (`zh` → `zh_CN`, `pt` → `pt_BR`).

### Comment la langue est choisie
1. La langue que vous avez choisie manuellement avec `/shopkeep lang <code>`, le cas échéant.
2. Sinon **Auto** : la langue de votre client Minecraft (`zh_TW`, `zh_HK` et `zh_MO` utilisent le chinois traditionnel, toutes les autres variantes du chinois utilisent le simplifié).
3. Sinon l'anglais.

Toute clé manquante dans un fichier de langue revient automatiquement à l'anglais : une traduction partielle n'affiche donc jamais de clés brutes.

### Modifier ou ajouter une langue
Au premier démarrage, les fichiers de traduction fournis sont copiés dans `plugins/ShopKeeperPlus/language/`. Les fichiers existants ne sont **jamais écrasés** : vos modifications sont donc préservées lors des mises à jour.

*   **Modifier une langue :** ouvrez par ex. `plugins/ShopKeeperPlus/language/de.yml`, changez les valeurs, puis exécutez `/shopkeep reload`.
*   **Ajouter une langue :** copiez `en.yml` en `<code>.yml` (par ex. `it.yml`), traduisez les valeurs, définissez `meta.name` (et `meta.english-name`), puis exécutez `/shopkeep reload`. Elle apparaît automatiquement dans `/shopkeep lang` et dans l'autocomplétion.

Règles pour les traducteurs :
*   Les couleurs utilisent `&` (par ex. `&a` vert, `&c` rouge, `&7` gris).
*   Les variables comme `{name}`, `{page}` ou `{amount}` sont remplacées par le plugin. Laissez-les exactement telles quelles.
*   Gardez chaque valeur entre `"guillemets doubles"`.

---

## Utilisation

### Pour les administrateurs (créer une boutique)
1. Placez-vous là où vous voulez le marchand.
2. Tapez `/shopkeep` pour un villageois ou `/shopkeep type <entity>` pour un autre mob (par exemple `/shopkeep type iron_golem`).
3. Faites **Shift + clic droit** sur le marchand pour ouvrir l'éditeur.
4. Placez l'**objet reçu** sur la ligne du haut.
5. Placez le **premier objet requis** sur la ligne du bas et, si vous le souhaitez, un **deuxième objet requis** sur la ligne du milieu.
6. Fermez l'éditeur pour enregistrer. Utilisez les flèches pour ajouter d'autres échanges sur d'autres pages.
7. Facultatif : modifiez l'équipement, le nom, le mode bébé ou les options de villageois avec les boutons de l'éditeur.

### Pour les joueurs (commercer)
1. Faites un **clic droit** sur le marchand pour ouvrir la boutique.
2. Parcourez les échanges (utilisez les flèches pour changer de page).
3. Cliquez sur un échange que vous pouvez payer pour ouvrir l'écran de confirmation.
4. Cliquez sur **Acheter**. Cliquez à nouveau pour acheter davantage.
5. Envie d'une autre langue ? Exécutez `/shopkeep lang <code>` (ou `/shopkeep lang auto`).

---

## Configuration

Le plugin ne nécessite aucune configuration manuelle. Toutes les données sont générées et gérées automatiquement :

*   `plugins/ShopKeeperPlus/shopdata/` - le fichier `.yml` de chaque marchand.
*   `plugins/ShopKeeperPlus/language/` - les fichiers de traduction (`en.yml`, `de.yml`, ...). Modifiables.
*   `plugins/ShopKeeperPlus/playerlang.yml` - langues choisies manuellement avec `/shopkeep lang`.
*   Les échanges, l'équipement et les objets sont sérialisés en Base64 pour conserver toutes les données NBT/DataComponent.
