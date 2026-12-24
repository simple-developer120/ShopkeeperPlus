# ShopKeeperPlus

[English](README.md) | **简体中文** | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md)

一款高度可定制、功能完善的 PaperMC 商人插件。你可以创建自定义实体（村民、流浪商人、僵尸村民），并为其设置完全自定义的交易、装备和行为，不再受原版村民交易系统的限制。插件向玩家显示的所有内容都已翻译成 **11 种语言**，并会自动适配每位玩家的语言。

## 兼容性

*   **平台：** PaperMC（以及 Purpur / Pufferfish 等衍生服务端）
*   **Minecraft 版本：** 1.20.5+ 至 26.3+
*   **Java 版本：** Java 21 或更高（Paper 26.1+ 推荐使用 Java 25）

---

## 功能

### 1. 自定义实体商人
*   可生成 **村民**、**流浪商人** 或 **僵尸村民** 作为商人。
*   **幼年支持：** 与原版不同，幼年实体也可以交易！
*   **徽章颜色：** 可独立于职业更改村民的徽章颜色（等级 1-5）。
*   **职业与群系：** 可更改村民的职业和群系（村民类型）。
*   **装备编辑器：** 可为商人设置自定义的头部、胸部、腿部、脚部、主手和副手装备。
*   **自定义名称：** 可使用颜色代码（`&`）重命名商人。名称默认隐藏，鼠标悬停或注视时显示。
*   **注视玩家：** 商人会平滑地将头转向附近的玩家（处于 Vanish 隐身模式的玩家会被忽略）。
*   **WorldGuard 绕过：** 即使在设置了 `mob-spawning: deny` 的区域内也能成功生成。

### 2. 高级交易编辑器 GUI
*   **Shift + 右键** 点击商人即可打开编辑器。
*   **每页 9 个交易**，最多 **20 页**（每个商店最多 180 个自定义交易）。
*   **纵向布局：** 产物（上）、价格 2（中，可选）、价格 1（下）。
*   **DataComponent 保护：** 物品通过 Base64 字节序列化保存并严格比对。NBT/DataComponent 不一致的物品（例如描述或附魔不同）会被拒绝。
*   **无物品错位：** 空槽位处理得当，物品不会“跳”到其他槽位。

### 3. 自定义商店 GUI
*   自定义构建的 GUI，模仿原版交易界面，但不受原版限制。
*   **自动填充：** 点击某个交易，会自动把所需物品从背包移入价格槽。
*   **快速交易：** 购买后会立即从背包重新填充价格槽，可连续快速购买。
*   **防复制：** 物品不足时显示灰色玻璃板预览并阻止交易。
*   **严格交易：** 提供的物品与所需 DataComponent 不完全一致时，交易会被取消。

### 4. 多语言支持
*   内置 **11 种语言**：英语、简体中文、繁体中文、俄语、德语、西班牙语、法语、巴西葡萄牙语、土耳其语、日语和韩语。
*   **自动模式（默认）：** 每位玩家会自动看到与其 Minecraft 客户端语言一致的界面。控制台使用服务器的系统语言。不支持的语言会回退为英语。
*   **手动模式：** 任何玩家都可以用 `/shopkeep lang <代码>` 选择语言，用 `/shopkeep lang auto` 恢复自动检测。所选语言在重启后仍会保留。
*   **全部已翻译：** 聊天消息、GUI 标题、按钮名称与描述、命令帮助，以及重命名时使用的取消词。
*   **易于扩展：** 翻译文件是位于 `plugins/ShopKeeperPlus/language/` 的纯 YAML 文件，无需改动代码即可编辑或添加自己的语言（见“语言”一节）。

### 5. 数据与保护
*   **YAML 存储：** 每个商人都保存在 `plugins/ShopKeeperPlus/shopdata/<随机名称>.yml` 中。
*   **自动重生：** 服务器重启或插件重载后，商人会在保存的位置自动重生。
*   **孤儿清理：** 区块加载时自动清除残留的幽灵实体。
*   **无敌：** 商人免疫一切伤害（火焰、爆炸、`/kill`、`/killall`），且不会被推动。
*   **营业/打烊状态：** 可通过编辑器中的开关（绿色/红色旗帜）临时关闭某个商人的交易。

---

## 命令

| 命令 | 说明 |
| :--- | :--- |
| `/shopkeep` | 在你的位置生成一个默认的村民商人。 |
| `/shopkeep type <entity>` | 生成指定实体的商人（例如 `wandering_trader`、`zombie_villager`）。 |
| `/shopkeep delete <name>` | 删除商人及其 YAML 文件。 |
| `/shopkeep movehere <name>` | 将商人移动到你当前的位置。 |
| `/shopkeep tp <name>` | 将你传送到商人所在的位置。 |
| `/shopkeep rename <name> <newName>` | 重命名商人及其 YAML 文件。支持颜色代码（`&`）。 |
| `/shopkeep changetype <name> <type>` | 更改现有商人的实体类型并重新生成。 |
| `/shopkeep lang [Auto\|<language>]` | 更改**你自己**的语言（如 `de`、`ru`、`zh_CN`、`zh_TW`），或切换回 `Auto`。不带参数时显示当前语言和可用语言。默认所有人都可使用。 |
| `/shopkeep reload` | 重载插件，包括所有语言文件。 |

别名：`/sok`、`/shopk`

---

## 权限

| 权限 | 默认 | 说明 |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | 可使用 `/shopkeep` 命令及其除 `lang` 以外的所有子命令。 |
| `shopkeeperplus.editor` | `op` | 可通过 **Shift + 右键** 打开编辑器 GUI。 |
| `shopkeeperplus.lang` | `true` | 可使用 `/shopkeep lang`（更改自己的语言）。 |

---

## 语言

| 代码 | 语言 |
| :--- | :--- |
| `en` | English（默认 / 回退语言） |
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

`/shopkeep lang` 也接受语言名称（`Deutsch`、`German`、`chinese simplified`）和简写代码（`zh` → `zh_CN`，`pt` → `pt_BR`）。

### 语言的选择顺序
1. 你用 `/shopkeep lang <代码>` 手动选择的语言（如果有）。
2. 否则为 **Auto**：你的 Minecraft 客户端语言（`zh_TW`、`zh_HK`、`zh_MO` 使用繁体中文，其他中文变体使用简体中文）。
3. 否则使用英语。

语言文件中缺失的键会自动回退为英语，因此不完整的翻译不会显示原始键名。

### 编辑或添加语言
翻译文件位于源码的 `src/main/resources/language/*.yml`。首次启动时会复制到 `plugins/ShopKeeperPlus/language/`。已存在的文件**绝不会被覆盖**，因此更新插件时你的修改是安全的。

*   **编辑语言：** 打开例如 `plugins/ShopKeeperPlus/language/de.yml`，修改内容后执行 `/shopkeep reload`。
*   **添加语言：** 将 `en.yml` 复制为 `<代码>.yml`（例如 `it.yml`），翻译内容，设置 `meta.name`（及 `meta.english-name`），然后执行 `/shopkeep reload`。新语言会自动出现在 `/shopkeep lang` 及其 Tab 补全中。

翻译规则：
*   颜色使用 `&`（例如 `&a` 绿色、`&c` 红色、`&7` 灰色）。
*   `{name}`、`{page}`、`{amount}` 等占位符会由插件替换，请原样保留。
*   每个值都必须放在 `"双引号"` 内。

---

## 使用方法

### 管理员（创建商店）
1. 站在你想放置商人的位置。
2. 输入 `/shopkeep`（或 `/shopkeep type <entity>`）。
3. **Shift + 右键** 点击商人，打开编辑器。
4. 将想要的 **产物** 放在最上方的槽位。
5. 放入所需的 **价格 1**（下）和可选的 **价格 2**（中）物品。
6. 关闭 GUI 即可保存交易。
7. 使用 **下一页** 箭头添加更多交易。

### 玩家（交易）
1. **右键** 点击商人，打开商店 GUI。
2. 浏览交易（使用箭头翻页）。
3. 点击某个交易，从背包自动填充价格物品。
4. 点击 **产物** 进行购买。你可以快速连续点击，一次购买多个！
5. 想换语言？执行 `/shopkeep lang <代码>`（或 `/shopkeep lang auto`）。

---

## 配置

插件无需手动配置，所有数据均自动生成和管理：

*   `plugins/ShopKeeperPlus/shopdata/` - 每个商人的 `.yml` 文件。
*   `plugins/ShopKeeperPlus/language/` - 翻译文件（`en.yml`、`de.yml` 等），可自由编辑。
*   `plugins/ShopKeeperPlus/playerlang.yml` - 通过 `/shopkeep lang` 手动选择的语言。
*   交易、装备和物品均通过 Base64 序列化，以完整保留所有 NBT/DataComponent 数据。
