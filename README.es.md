# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md) | **Español** | [Français](README.fr.md) | [Português (Brasil)](README.pt_BR.md) | [Türkçe](README.tr.md) | [日本語](README.ja.md) | [한국어](README.ko.md)

**Convierte cualquier mob en una tienda totalmente personalizada.** Aldeanos, Comerciantes errantes, Aldeanos zombi, Zombis, Creepers, Vacas, Golems de hierro, Cerdos... si es un mob vivo que se puede generar, puede vender tus objetos. Cada tendero tiene sus propios intercambios ilimitados, equipo, nombre y aspecto, y no está limitado por el sistema de comerciantes de vanilla. Todo lo que ven los jugadores está **traducido a 11 idiomas** y se adapta al idioma del cliente de cada jugador.

**[Descárgalo en Modrinth](https://modrinth.com/plugin/shopkeeperplus)**: ¡gracias a todos por casi 2000 descargas en el primer mes!

## Compatibilidad

*   **Plataforma:** PaperMC (y forks como Purpur / Pufferfish)
*   **Versión de Minecraft:** 1.20.5+ hasta 26.3+
*   **Versión de Java:** Java 21 o superior (se recomienda Java 25 para Paper 26.1+)

---

## Características

### 1. Tiendas con cualquier mob
*   **Cualquier mob vivo puede ser tendero:** `/shopkeep type <entity>` acepta cualquier entidad viva que se pueda generar (p. ej. `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Cambia de mob cuando quieras:** `/shopkeep changetype <name> <type>` cambia el mob y conserva todos los intercambios, el equipo y los ajustes.
*   **Tenderos seguros:** IA desactivada, invulnerables, silenciosos, sin colisión, sin drops y nunca desaparecen.
*   **Modo bebé para todos los mobs que lo tienen:** ¡a diferencia de vanilla, los bebés pueden comerciar!
*   **Extras para aldeanos:** cambia el color de la insignia (niveles 1-5), la profesión y el bioma (tipo de aldeano). Los aldeanos zombi pueden cambiar de profesión.
*   **Editor de equipo:** da a cualquier tendero armadura, armas u objetos en las ranuras de cabeza, pecho, piernas, pies, mano principal y mano secundaria.
*   **Nombres personalizados:** renombra a los tenderos con códigos de color (`&`). El nombre permanece oculto hasta que miras al tendero.
*   **Mirar al jugador:** los tenderos giran suavemente hacia el jugador más cercano en un radio de 8 bloques (se ignoran los jugadores en vanish o invisibles).
*   **Compatible con WorldGuard:** los tenderos aparecen incluso en regiones con `mob-spawning: deny`.

### 2. Editor avanzado de intercambios
*   Abre el editor con **Shift + clic derecho** sobre un tendero.
*   **9 intercambios por página**, hasta **20 páginas** (180 intercambios personalizados por tienda).
*   **Diseño vertical sencillo**, un intercambio por columna:

    | Fila del editor | Ranuras | Objeto |
    | :--- | :--- | :--- |
    | Fila superior | 0-8 | **Objeto recibido** (lo que obtiene el jugador) |
    | Fila central | 9-17 | **Segundo objeto requerido** (opcional) |
    | Fila inferior | 18-26 | **Primer objeto requerido** |

*   Los objetos nunca «saltan» a otra ranura al guardar. Los intercambios se guardan al cerrar el editor o cambiar de página.
*   **Coincidencia exacta de objetos:** los objetos se guardan y comparan como datos Base64 completos, así que la descripción, los encantamientos, los nombres y el resto de componentes de datos deben coincidir exactamente.
*   **Botones del editor:** equipo, renombrar, interruptor abierto/cerrado (estandarte verde/rojo), mover al tendero, eliminar, modo bebé y las opciones de aldeano.

### 3. Interfaz de tienda personalizada
*   Una interfaz hecha a medida, sin los límites de la pantalla de comercio de vanilla: **usos ilimitados** en cada intercambio.
*   **Lista de intercambios:** hasta 18 intercambios por página con botones de página anterior/siguiente.
*   **Pantalla de confirmación:** haz clic en un intercambio que puedas pagar para abrir una pequeña pantalla con el nombre del tendero como título:

    `Volver | cristal | Objeto 1 | cristal | Objeto 2 | flecha | Comprar`

    Muestra los objetos requeridos y cuántos tienes. Haz clic en **Comprar** para adquirirlo. Si puedes pagar el mismo intercambio otra vez, te quedas en la pantalla y puedes comprar de forma repetida. Si no, vuelves a la lista de intercambios.
*   Si no tienes todos los objetos requeridos, el tendero dice «no» y la pantalla de confirmación no se abre.
*   **No se guarda nada dentro de la interfaz.** Tus objetos solo se retiran en el momento de pulsar Comprar, y tu inventario se comprueba de nuevo justo antes de completar el intercambio.

### 4. Protección contra exploits
*   **Los objetos de la interfaz de tienda no se pueden sacar**, con ningún tipo de clic: Shift+clic, arrastrar, doble clic, teclas numéricas, clic central en creativo y paquetes del inventario creativo.
*   **Protegido contra clics en spam** y trampas tipo «fast use»: reabrir la tienda repetidamente no puede desbloquear la interfaz.
*   Los objetos exclusivos de la interfaz están marcados y se **eliminan automáticamente** si acaban en un inventario, en el suelo o en el cursor. Esto también limpia objetos que se filtraron en versiones anteriores.
*   Las interfaces del editor y del equipo están protegidas contra los mismos trucos.

### 5. Soporte multilingüe
*   Incluye **11 idiomas**: inglés, chino simplificado, chino tradicional, ruso, alemán, español, francés, portugués de Brasil, turco, japonés y coreano.
*   **Modo automático (por defecto):** cada jugador ve el plugin en el idioma de su cliente de Minecraft. La consola usa el idioma del sistema del servidor. Los idiomas no compatibles recurren al inglés.
*   **Modo manual:** los jugadores eligen un idioma con `/shopkeep lang <código>` y vuelven a la detección automática con `/shopkeep lang auto`. La elección se recuerda tras los reinicios.
*   **Todo está traducido:** mensajes de chat, títulos de interfaces, nombres y descripciones de botones, ayuda de comandos y la palabra para cancelar un renombrado.
*   **Fácil de ampliar:** los archivos de traducción son YAML sencillo en `plugins/ShopKeeperPlus/language/`. Edítalos o añade tu propio idioma sin tocar código (consulta la sección Idiomas más abajo).

### 6. Datos y fiabilidad
*   **Almacenamiento YAML:** cada tendero se guarda en `plugins/ShopKeeperPlus/shopdata/<nombre_aleatorio>.yml`.
*   **Reaparición automática:** los tenderos que faltan reaparecen en sus ubicaciones guardadas tras un reinicio o una recarga del plugin (y se comprueba cada 30 segundos).
*   **Limpieza de huérfanos:** las entidades duplicadas sobrantes se eliminan automáticamente al cargar los chunks.
*   **Estado abierto/cerrado:** desactiva temporalmente los intercambios de un tendero con el estandarte del editor.
*   **Métricas anónimas:** el plugin usa [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260). No se envían datos personales ni el contenido de las tiendas. Los propietarios del servidor pueden desactivarlo en `plugins/bStats/config.yml`.

---

## Comandos

| Comando | Descripción |
| :--- | :--- |
| `/shopkeep` | Genera un tendero aldeano por defecto en tu ubicación. |
| `/shopkeep type <entity>` | Genera un tendero de cualquier mob vivo (p. ej. `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Elimina al tendero y borra su archivo YAML. |
| `/shopkeep movehere <name>` | Mueve al tendero a tu ubicación actual. |
| `/shopkeep tp <name>` | Te teletransporta a la ubicación del tendero. |
| `/shopkeep rename <name> <newName>` | Renombra al tendero y su archivo YAML. Admite códigos de color (`&`). |
| `/shopkeep changetype <name> <type>` | Cambia el mob de un tendero existente y lo regenera. Se conservan los intercambios. |
| `/shopkeep lang [Auto\|<language>]` | Cambia **tu** idioma (p. ej. `de`, `ru`, `zh_CN`, `zh_TW`) o vuelve a `Auto`. Sin argumentos muestra tu idioma actual y los disponibles. Disponible para todos por defecto. |
| `/shopkeep reload` | Recarga el plugin, incluidos todos los archivos de idioma. |

Alias: `/sok`, `/shopk`

---

## Permisos

| Permiso | Por defecto | Descripción |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | Acceso al comando `/shopkeep` y a todos sus subcomandos excepto `lang`. |
| `shopkeeperplus.editor` | `op` | Acceso a la interfaz del editor con **Shift + clic derecho**. |
| `shopkeeperplus.lang` | `true` | Acceso a `/shopkeep lang` (cambiar tu propio idioma). |

---

## Idiomas

| Código | Idioma |
| :--- | :--- |
| `en` | English (por defecto / alternativo) |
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

`/shopkeep lang` también acepta el nombre del idioma (`Deutsch`, `German`, `chinese simplified`) y códigos cortos (`zh` → `zh_CN`, `pt` → `pt_BR`).

### Cómo se elige el idioma
1. El idioma que elegiste manualmente con `/shopkeep lang <código>`, si existe.
2. Si no, **Auto**: el idioma de tu cliente de Minecraft (`zh_TW`, `zh_HK` y `zh_MO` usan chino tradicional; el resto de variantes de chino usan simplificado).
3. Si no, inglés.

Cualquier clave que falte en un archivo de idioma recurre automáticamente al inglés, así que una traducción parcial nunca muestra claves sin traducir.

### Editar o añadir un idioma
En el primer arranque, los archivos de traducción incluidos se copian a `plugins/ShopKeeperPlus/language/`. Los archivos existentes **nunca se sobrescriben**, así que tus cambios están a salvo en las actualizaciones.

*   **Editar un idioma:** abre p. ej. `plugins/ShopKeeperPlus/language/de.yml`, cambia los valores y ejecuta `/shopkeep reload`.
*   **Añadir un idioma:** copia `en.yml` como `<código>.yml` (p. ej. `it.yml`), traduce los valores, define `meta.name` (y `meta.english-name`) y ejecuta `/shopkeep reload`. Aparecerá automáticamente en `/shopkeep lang` y en el autocompletado.

Reglas para traductores:
*   Los colores usan `&` (p. ej. `&a` verde, `&c` rojo, `&7` gris).
*   El plugin sustituye marcadores como `{name}`, `{page}` o `{amount}`. Déjalos exactamente como están.
*   Mantén cada valor entre `"comillas dobles"`.

---

## Cómo usarlo

### Para administradores (crear una tienda)
1. Colócate donde quieras al tendero.
2. Escribe `/shopkeep` para un aldeano o `/shopkeep type <entity>` para cualquier otro mob (por ejemplo `/shopkeep type iron_golem`).
3. Haz **Shift + clic derecho** sobre el tendero para abrir el editor.
4. Pon el **objeto recibido** en la fila superior.
5. Pon el **primer objeto requerido** en la fila inferior y, opcionalmente, un **segundo objeto requerido** en la fila central.
6. Cierra el editor para guardar. Usa las flechas para añadir más intercambios en otras páginas.
7. Opcional: cambia el equipo, el nombre, el modo bebé o las opciones de aldeano con los botones del editor.

### Para jugadores (comerciar)
1. Haz **clic derecho** sobre el tendero para abrir la tienda.
2. Explora los intercambios (usa las flechas para cambiar de página).
3. Haz clic en un intercambio que puedas pagar para abrir la pantalla de confirmación.
4. Haz clic en **Comprar**. Vuelve a hacer clic para comprar más.
5. ¿Quieres otro idioma? Ejecuta `/shopkeep lang <código>` (o `/shopkeep lang auto`).

---

## Configuración

El plugin no necesita configuración manual. Todos los datos se generan y gestionan automáticamente:

*   `plugins/ShopKeeperPlus/shopdata/` - el archivo `.yml` de cada tendero.
*   `plugins/ShopKeeperPlus/language/` - los archivos de traducción (`en.yml`, `de.yml`, ...). Editables.
*   `plugins/ShopKeeperPlus/playerlang.yml` - idiomas elegidos manualmente con `/shopkeep lang`.
*   Los intercambios, el equipo y los objetos se serializan con Base64 para conservar todos los datos NBT/DataComponent.
