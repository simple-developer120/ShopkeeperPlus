# ShopKeeperPlus

[English](README.md) | [简体中文](README.zh_CN.md) | [繁體中文](README.zh_TW.md) | [Русский](README.ru.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Français](README.fr.md) | [Português (Brasil)](README.pt_BR.md) | **Türkçe** | [日本語](README.ja.md) | [한국어](README.ko.md)

**Herhangi bir mob'u tamamen özelleştirilebilir bir dükkana dönüştürün.** Köylüler, Gezgin Tüccarlar, Zombi Köylüler, Zombiler, Creeper'lar, İnekler, Demir Golemler, Domuzlar... oluşturulabilen canlı bir mob ise eşyalarınızı satabilir. Her dükkancının kendi sınırsız takasları, ekipmanı, adı ve görünümü vardır ve vanilla tüccar sisteminin sınırlarına bağlı değildir. Oyuncuların gördüğü her şey **11 dile çevrilmiştir** ve her oyuncunun istemci diline uyum sağlar.

**[Modrinth'ten indir](https://modrinth.com/plugin/shopkeeperplus)**: ilk ayda neredeyse 2000 indirme için herkese teşekkürler!

## Uyumluluk

*   **Platform:** PaperMC (ve Purpur / Pufferfish gibi fork'lar)
*   **Minecraft Sürümü:** 1.20.5+ ile 26.3+ arası
*   **Java Sürümü:** Java 21 veya üzeri (Paper 26.1+ için Java 25 önerilir)

---

## Özellikler

### 1. Her Mob'dan Dükkan
*   **Her canlı mob dükkancı olabilir:** `/shopkeep type <entity>` oluşturulabilen her canlı varlığı kabul eder (örn. `villager`, `wandering_trader`, `zombie_villager`, `zombie`, `creeper`, `cow`, `iron_golem`, `pig`, `skeleton`).
*   **Mob'u istediğiniz zaman değiştirin:** `/shopkeep changetype <name> <type>` mob'u değiştirir ama tüm takasları, ekipmanı ve ayarları korur.
*   **Güvenli dükkancılar:** YZ kapalı, ölümsüz, sessiz, çarpışmasız, eşya düşürmez ve asla kaybolmaz.
*   **Yavru formu olan her mob için bebek modu:** vanilla'nın aksine yavrular da takas yapabilir!
*   **Köylülere özel seçenekler:** rozet rengini (Seviye 1-5), mesleği ve biyomu (köylü türü) değiştirin. Zombi köylüler mesleğini değiştirebilir.
*   **Ekipman düzenleyici:** herhangi bir dükkancıya kafa, göğüs, bacak, ayak, ana el ve ikinci el yuvalarında zırh, silah veya eşya verin.
*   **Özel adlar:** dükkancıları renk kodlarıyla (`&`) yeniden adlandırın. Ad, dükkancıya bakana kadar gizli kalır.
*   **Oyuncuya bakma:** dükkancılar 8 blok içindeki en yakın oyuncuya doğru yumuşakça döner (vanish modundaki veya görünmez oyuncular yok sayılır).
*   **WorldGuard uyumlu:** dükkancılar `mob-spawning: deny` olan bölgelerde bile oluşturulur.

### 2. Gelişmiş Takas Düzenleyici
*   Bir dükkancıya **Shift + Sağ Tık** ile düzenleyiciyi açın.
*   **Sayfa başına 9 takas**, en fazla **20 sayfa** (dükkan başına 180 özel takas).
*   **Basit dikey düzen**, her sütunda bir takas:

    | Düzenleyici satırı | Yuvalar | Eşya |
    | :--- | :--- | :--- |
    | Üst satır | 0-8 | **Alınan eşya** (oyuncunun aldığı şey) |
    | Orta satır | 9-17 | **İkinci gerekli eşya** (isteğe bağlı) |
    | Alt satır | 18-26 | **Birinci gerekli eşya** |

*   Kaydederken eşyalar asla başka bir yuvaya «sıçramaz». Takaslar düzenleyiciyi kapattığınızda veya sayfa değiştirdiğinizde kaydedilir.
*   **Kesin eşya eşleşmesi:** eşyalar tam Base64 verisi olarak saklanır ve karşılaştırılır; bu yüzden açıklama, büyüler, adlar ve tüm diğer veri bileşenleri birebir eşleşmelidir.
*   **Düzenleyici düğmeleri:** ekipman, yeniden adlandırma, açık/kapalı anahtarı (yeşil/kırmızı bayrak), dükkancıyı taşıma, silme, bebek modu ve köylü seçenekleri.

### 3. Özel Dükkan Arayüzü
*   Vanilla tüccar ekranının sınırları olmayan, özel yapım bir arayüz: her takas için **sınırsız kullanım**.
*   **Takas listesi:** sayfa başına en fazla 18 takas, önceki/sonraki sayfa düğmeleriyle.
*   **Onay ekranı:** karşılayabildiğiniz bir takasa tıklayın; başlığı dükkancının adı olan küçük bir ekran açılır:

    `Geri | cam | Eşya 1 | cam | Eşya 2 | ok | Satın Al`

    Gerekli eşyaları ve kaç tanesine sahip olduğunuzu gösterir. Satın almak için **Satın Al**'a tıklayın. Aynı takası tekrar karşılayabiliyorsanız ekranda kalırsınız ve art arda satın alabilirsiniz. Aksi halde takas listesine dönersiniz.
*   Gerekli eşyaların hepsine sahip değilseniz dükkancı «hayır» der ve onay ekranı açılmaz.
*   **Arayüzün içinde hiçbir şey tutulmaz.** Eşyalarınız yalnızca Satın Al'a bastığınız anda alınır ve envanteriniz takas tamamlanmadan hemen önce tekrar kontrol edilir.

### 4. Exploit Koruması
*   **Dükkan arayüzündeki eşyalar dışarı alınamaz**, hiçbir tıklama türüyle: Shift+tık, sürükleme, çift tık, sayı tuşları, yaratıcı modda orta tık ve yaratıcı envanter paketleri.
*   **Spam tıklamalara** ve «fast use» tarzı hilelere karşı korumalıdır: dükkanı art arda yeniden açmak arayüzün korumasını kaldıramaz.
*   Yalnızca arayüze ait eşyalar işaretlenir ve bir envantere, yere veya imlece geçerlerse **otomatik olarak silinir**. Bu, eski sürümlerde sızmış eşyaları da temizler.
*   Düzenleyici ve ekipman arayüzleri de aynı hilelere karşı korunur.

### 5. Çoklu Dil Desteği
*   **11 dil** dahildir: İngilizce, Basitleştirilmiş Çince, Geleneksel Çince, Rusça, Almanca, İspanyolca, Fransızca, Brezilya Portekizcesi, Türkçe, Japonca ve Korece.
*   **Otomatik mod (varsayılan):** her oyuncu eklentiyi Minecraft istemcisinin dilinde görür. Konsol sunucunun sistem dilini kullanır. Desteklenmeyen diller İngilizceye döner.
*   **Manuel mod:** oyuncular `/shopkeep lang <kod>` ile dil seçer ve `/shopkeep lang auto` ile otomatik algılamaya döner. Seçim yeniden başlatmalardan sonra da hatırlanır.
*   **Her şey çevrilmiştir:** sohbet mesajları, arayüz başlıkları, düğme adları ve açıklamaları, komut yardımı ve yeniden adlandırmayı iptal etmek için kullanılan kelime.
*   **Genişletmesi kolay:** çeviri dosyaları `plugins/ShopKeeperPlus/language/` içinde düz YAML dosyalarıdır. Koda dokunmadan düzenleyebilir veya kendi dilinizi ekleyebilirsiniz (aşağıdaki Diller bölümüne bakın).

### 6. Veri ve Güvenilirlik
*   **YAML depolama:** her dükkancı `plugins/ShopKeeperPlus/shopdata/<rastgele_ad>.yml` içine kaydedilir.
*   **Otomatik yeniden oluşma:** eksik dükkancılar, yeniden başlatma veya eklenti yeniden yüklemesinden sonra kayıtlı konumlarında yeniden oluşturulur (ve her 30 saniyede bir kontrol edilir).
*   **Artık varlık temizliği:** geride kalan kopya varlıklar chunk'lar yüklenirken otomatik olarak silinir.
*   **Açık/Kapalı durumu:** düzenleyicideki bayrakla bir dükkancının takaslarını geçici olarak kapatın.
*   **Anonim metrikler:** eklenti [bStats](https://bstats.org/plugin/bukkit/ShopKeeperPlus/36260) kullanır. Kişisel veri veya dükkan içeriği gönderilmez. Sunucu sahipleri `plugins/bStats/config.yml` içinden devre dışı bırakabilir.

---

## Komutlar

| Komut | Açıklama |
| :--- | :--- |
| `/shopkeep` | Konumunuzda varsayılan bir Köylü dükkancısı oluşturur. |
| `/shopkeep type <entity>` | Herhangi bir canlı mob'dan dükkancı oluşturur (örn. `wandering_trader`, `zombie`, `iron_golem`). |
| `/shopkeep delete <name>` | Dükkancıyı siler ve YAML dosyasını kaldırır. |
| `/shopkeep movehere <name>` | Dükkancıyı bulunduğunuz konuma taşır. |
| `/shopkeep tp <name>` | Sizi dükkancının konumuna ışınlar. |
| `/shopkeep rename <name> <newName>` | Dükkancıyı ve YAML dosyasını yeniden adlandırır. Renk kodlarını (`&`) destekler. |
| `/shopkeep changetype <name> <type>` | Mevcut bir dükkancının mob türünü değiştirir ve yeniden oluşturur. Takaslar korunur. |
| `/shopkeep lang [Auto\|<language>]` | **Kendi** dilinizi değiştirir (örn. `de`, `ru`, `zh_CN`, `zh_TW`) veya `Auto`'ya döner. Argümansız kullanıldığında mevcut dilinizi ve mevcut dilleri gösterir. Varsayılan olarak herkes kullanabilir. |
| `/shopkeep reload` | Eklentiyi, tüm dil dosyaları dahil, yeniden yükler. |

Kısayollar: `/sok`, `/shopk`

---

## İzinler

| İzin | Varsayılan | Açıklama |
| :--- | :--- | :--- |
| `shopkeeperplus.admin` | `op` | `/shopkeep` komutuna ve `lang` dışındaki tüm alt komutlarına erişim. |
| `shopkeeperplus.editor` | `op` | **Shift + Sağ Tık** ile Düzenleyici arayüzüne erişim. |
| `shopkeeperplus.lang` | `true` | `/shopkeep lang` erişimi (kendi dilini değiştirme). |

---

## Diller

| Kod | Dil |
| :--- | :--- |
| `en` | English (varsayılan / yedek) |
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

`/shopkeep lang` ayrıca dil adını (`Deutsch`, `German`, `chinese simplified`) ve kısa kodları (`zh` → `zh_CN`, `pt` → `pt_BR`) kabul eder.

### Dil nasıl seçilir
1. `/shopkeep lang <kod>` ile elle seçtiğiniz dil, varsa.
2. Aksi halde **Auto**: Minecraft istemcinizin dili (`zh_TW`, `zh_HK` ve `zh_MO` Geleneksel Çince kullanır, diğer tüm Çince varyantları Basitleştirilmiş kullanır).
3. Aksi halde İngilizce.

Bir dil dosyasında eksik olan her anahtar otomatik olarak İngilizceye döner, böylece kısmi bir çeviri hiçbir zaman ham anahtarları göstermez.

### Dil düzenleme veya ekleme
İlk başlatmada birlikte gelen çeviri dosyaları `plugins/ShopKeeperPlus/language/` klasörüne kopyalanır. Mevcut dosyaların üzerine **asla yazılmaz**, böylece düzenlemeleriniz güncellemelerde güvende kalır.

*   **Dili düzenleme:** örneğin `plugins/ShopKeeperPlus/language/de.yml` dosyasını açın, değerleri değiştirin ve `/shopkeep reload` çalıştırın.
*   **Dil ekleme:** `en.yml` dosyasını `<kod>.yml` olarak kopyalayın (örn. `it.yml`), değerleri çevirin, `meta.name` (ve `meta.english-name`) değerlerini ayarlayın ve `/shopkeep reload` çalıştırın. Otomatik olarak `/shopkeep lang` içinde ve sekme tamamlamada görünür.

Çevirmenler için kurallar:
*   Renkler `&` kullanır (örn. `&a` yeşil, `&c` kırmızı, `&7` gri).
*   `{name}`, `{page}` veya `{amount}` gibi yer tutucular eklenti tarafından değiştirilir. Bunları tam olarak yazıldığı gibi bırakın.
*   Her değeri `"çift tırnak"` içinde tutun.

---

## Nasıl Kullanılır

### Yöneticiler için (dükkan oluşturma)
1. Dükkancıyı istediğiniz yere gidip durun.
2. Köylü için `/shopkeep`, başka bir mob için `/shopkeep type <entity>` yazın (örneğin `/shopkeep type iron_golem`).
3. Düzenleyiciyi açmak için dükkancıya **Shift + Sağ Tık** yapın.
4. **Alınan eşyayı** üst satıra koyun.
5. **Birinci gerekli eşyayı** alt satıra, isteğe bağlı olarak **ikinci gerekli eşyayı** orta satıra koyun.
6. Kaydetmek için düzenleyiciyi kapatın. Diğer sayfalara daha fazla takas eklemek için okları kullanın.
7. İsteğe bağlı: düzenleyici düğmeleriyle ekipmanı, adı, bebek modunu veya köylü seçeneklerini değiştirin.

### Oyuncular için (takas)
1. Dükkanı açmak için dükkancıya **Sağ Tık** yapın.
2. Takaslara göz atın (sayfa değiştirmek için okları kullanın).
3. Onay ekranını açmak için karşılayabildiğiniz bir takasa tıklayın.
4. **Satın Al**'a tıklayın. Daha fazla almak için tekrar tıklayın.
5. Başka bir dil mi istiyorsunuz? `/shopkeep lang <kod>` (veya `/shopkeep lang auto`) çalıştırın.

---

## Yapılandırma

Eklenti manuel yapılandırma gerektirmez. Tüm veriler otomatik olarak oluşturulur ve yönetilir:

*   `plugins/ShopKeeperPlus/shopdata/` - her dükkancının `.yml` dosyası.
*   `plugins/ShopKeeperPlus/language/` - çeviri dosyaları (`en.yml`, `de.yml`, ...). Düzenlenebilir.
*   `plugins/ShopKeeperPlus/playerlang.yml` - `/shopkeep lang` ile elle seçilen diller.
*   Takaslar, ekipman ve eşyalar, tüm NBT/DataComponent verilerini korumak için Base64 ile serileştirilir.
