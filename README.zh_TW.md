# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | **繁體中文** | [Русский](README.ru.md) | [Deutsch](README.de.md)

一款高度可自訂、功能完整的 PaperMC 商人外掛。你可以建立自訂實體（村民、流浪商人、殭屍村民），並為其設定完全自訂的交易、裝備與行為，不再受原版村民交易系統的限制。外掛向玩家顯示的所有內容都已翻譯成 **11 種語言**，並會自動配合每位玩家的語言。

## 相容性

*   **平台：** PaperMC（以及 Purpur / Pufferfish 等衍生伺服器端）
*   **Minecraft 版本：** 1.20.5+ 至 26.3+
*   **Java 版本：** Java 21 或更高（Paper 26.1+ 建議使用 Java 25）

---

## 功能

### 1. 自訂實體商人
*   可生成 **村民**、**流浪商人** 或 **殭屍村民** 作為商人。
*   **幼年支援：** 與原版不同，幼年實體也可以交易！
*   **徽章顏色：** 可獨立於職業更改村民的徽章顏色（等級 1-5）。
*   **職業與生態域：** 可更改村民的職業與生態域（村民類型）。
*   **裝備編輯器：** 可為商人設定自訂的頭部、胸部、腿部、腳部、主手與副手裝備。
*   **自訂名稱：** 可使用顏色代碼（`&`）重新命名商人。名稱預設隱藏，滑鼠游標移上去或注視時才會顯示。
*   **注視玩家：** 商人會平滑地將頭轉向附近的玩家（處於 Vanish 隱身模式的玩家會被忽略）。
*   **WorldGuard 繞過：** 即使在設定了 `mob-spawning: deny` 的區域內也能成功生成。

### 2. 進階交易編輯器 GUI
*   **Shift + 右鍵** 點擊商人即可開啟編輯器。
*   **每頁 9 筆交易**，最多 **20 頁**（每間商店最多 180 筆自訂交易）。
*   **縱向配置：** 產物（上）、價格 2（中，選填）、價格 1（下）。
*   **DataComponent 保護：** 物品透過 Base64 位元組序列化儲存並嚴格比對。NBT/DataComponent 不一致的物品（例如描述或附魔不同）會被拒絕。
*   **無物品錯位：** 空欄位處理得當，物品不會「跳」到其他欄位。

### 3. 自訂商店 GUI
*   自行打造的 GUI，模仿原版交易介面，但不受原版限制。
*   **自動填入：** 點擊某筆交易，會自動把所需物品從背包移入價格欄位。
*   **快速交易：** 購買後會立即從背包重新填入價格欄位，可連續快速購買。
*   **防複製：** 物品不足時顯示灰色玻璃片預覽並阻止交易。
*   **嚴格交易：** 提供的物品與所需 DataComponent 不完全一致時，交易會被取消。

### 4. 多語言支援
*   內建 **11 種語言**：英文、簡體中文、繁體中文、俄文、德文、西班牙文、法文、巴西葡萄牙文、土耳其文、日文與韓文。
*   **自動模式（預設）：** 每位玩家會自動看到與其 Minecraft 用戶端語言一致的介面。主控台使用伺服器的系統語言。不支援的語言會退回英文。
*   **手動模式：** 任何玩家都可以用 `/shopkeep lang <代碼>` 選擇語言，用 `/shopkeep lang auto` 恢復自動偵測。所選語言在重新啟動後仍會保留。
*   **全部已翻譯：** 聊天訊息、GUI 標題、按鈕名稱與說明、指令說明，以及重新命名時使用的取消詞。
*   **容易擴充：** 翻譯檔是位於 `plugins/ShopKeeperPlus/language/` 的純 YAML 檔案，無需修改程式碼即可編輯或新增自己的語言（見「語言」一節）。

### 5. 資料與保護
*   **YAML 儲存：** 每位商人都儲存在 `plugins/ShopKeeperPlus/shopdata/<隨機名稱>.yml` 中。
*   **自動重生：** 伺服器重新啟動或外掛重新載入後，商人會在儲存的位置自動重生。
*   **殘留清理：** 區塊載入時自動清除殘留的幽靈實體。
*   **無敵：** 商人免疫一切傷害（火焰、爆炸、`/kill`、`/killall`），且不會被推動。
*   **營業/休息狀態：** 可透過編輯器中的開關（綠色/紅色旗幟）暫時關閉某位商人的交易。

---

## 指令

| 指令 | 說明 |
| :--- | :--- |
| `/shopkeep` | 在你的位置生成一個預設的村民商人。 |
| `/shopkeep type <entity>` | 生成指定實體的商人（例如 `wandering_trader`、`zombie_villager`）。 |
| `/shopkeep delete <name>` | 刪除商人及其 YAML 檔案。 |
| `/shopkeep movehere <name>` | 將商人移動到你目前的位置。 |
| `/shopkeep tp <name>` | 將你傳送到商人所在的位置。 |
| `/shopkeep rename <name> <newName>` | 重新命名商人及其 YAML 檔案。支援顏色代碼（`&`）。 |
| `/shopkeep changetype <name> <type>` | 更改現有商人的實體類型並重新生成。 |
| `/shopkeep lang [Auto\|<language>]` | 更改**你自己**的語言（如 `de`、`ru`、`zh_CN`、`zh_TW`），或切換回 `Auto`。不帶參數時顯示目前語言與可用語言。預設所有人都可使用。 |
| `/shopkeep reload` | 重新載入外掛，包括所有語言檔。 |

別名：`/sok`、`/shopk`

---

## 權限

| 權限 | 預設 | 說明 |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | 可使用 `/shopkeep` 指令及其除 `lang` 以外的所有子指令。 |
| `shopkeeperplus.editor` | `op` | 可透過 **Shift + 右鍵** 開啟編輯器 GUI。 |
| `shopkeeperplus.lang` | `true` | 可使用 `/shopkeep lang`（更改自己的語言）。 |

---

## 語言

| 代碼 | 語言 |
| :--- | :--- |
| `en` | English（預設 / 備用語言） |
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

`/shopkeep lang` 也接受語言名稱（`Deutsch`、`German`、`chinese simplified`）與簡寫代碼（`zh` → `zh_CN`，`pt` → `pt_BR`）。

### 語言的選擇順序
1. 你用 `/shopkeep lang <代碼>` 手動選擇的語言（如果有）。
2. 否則為 **Auto**：你的 Minecraft 用戶端語言（`zh_TW`、`zh_HK`、`zh_MO` 使用繁體中文，其他中文變體使用簡體中文）。
3. 否則使用英文。

語言檔中缺少的鍵會自動退回英文，因此不完整的翻譯不會顯示原始鍵名。

### 編輯或新增語言
翻譯檔位於原始碼的 `src/main/resources/language/*.yml`。首次啟動時會複製到 `plugins/ShopKeeperPlus/language/`。已存在的檔案**絕不會被覆蓋**，因此更新外掛時你的修改是安全的。

*   **編輯語言：** 開啟例如 `plugins/ShopKeeperPlus/language/de.yml`，修改內容後執行 `/shopkeep reload`。
*   **新增語言：** 將 `en.yml` 複製為 `<代碼>.yml`（例如 `it.yml`），翻譯內容，設定 `meta.name`（及 `meta.english-name`），然後執行 `/shopkeep reload`。新語言會自動出現在 `/shopkeep lang` 及其 Tab 補全中。

翻譯規則：
*   顏色使用 `&`（例如 `&a` 綠色、`&c` 紅色、`&7` 灰色）。
*   `{name}`、`{page}`、`{amount}` 等佔位符會由外掛替換，請原樣保留。
*   每個值都必須放在 `"雙引號"` 內。

---

## 使用方式

### 管理員（建立商店）
1. 站在你想放置商人的位置。
2. 輸入 `/shopkeep`（或 `/shopkeep type <entity>`）。
3. **Shift + 右鍵** 點擊商人，開啟編輯器。
4. 將想要的 **產物** 放在最上方的欄位。
5. 放入所需的 **價格 1**（下）與選填的 **價格 2**（中）物品。
6. 關閉 GUI 即可儲存交易。
7. 使用 **下一頁** 箭頭新增更多交易。

### 玩家（交易）
1. **右鍵** 點擊商人，開啟商店 GUI。
2. 瀏覽交易（使用箭頭換頁）。
3. 點擊某筆交易，從背包自動填入價格物品。
4. 點擊 **產物** 進行購買。你可以快速連續點擊，一次購買多個！
5. 想換語言？執行 `/shopkeep lang <代碼>`（或 `/shopkeep lang auto`）。

---

## 設定

外掛無需手動設定，所有資料均自動產生與管理：

*   `plugins/ShopKeeperPlus/shopdata/` - 每位商人的 `.yml` 檔案。
*   `plugins/ShopKeeperPlus/language/` - 翻譯檔（`en.yml`、`de.yml` 等），可自由編輯。
*   `plugins/ShopKeeperPlus/playerlang.yml` - 透過 `/shopkeep lang` 手動選擇的語言。
*   交易、裝備與物品均透過 Base64 序列化，以完整保留所有 NBT/DataComponent 資料。
