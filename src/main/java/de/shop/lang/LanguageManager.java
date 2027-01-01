package de.shop.lang;

import de.shop.VillagerShop;
import de.shop.platform.Platform;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads the language files from {@code plugins/ShopKeeperPlus/language/*.yml}
 * (copied from the jar's {@code language/} resources on first start) and resolves
 * which language a command sender should see.
 *
 * Resolution order for a sender:
 *   1. language chosen manually with {@code /shopkeep lang <code>}
 *   2. "Auto": the client language of the player (the JVM locale for the console)
 *   3. English
 *
 * Missing keys fall back to: bundled file of the same language, English, the key itself.
 */
public final class LanguageManager {

    public static final String AUTO = "auto";
    public static final String FALLBACK = "en";

    private static final String RESOURCE_DIR = "language/";

    /** Files shipped inside the jar. Extra *.yml files in the folder are picked up automatically. */
    private static final List<String> BUNDLED = List.of(
            "en", "zh_CN", "zh_TW", "ru", "de", "es", "fr", "pt_BR", "tr", "ja", "ko");

    private final VillagerShop plugin;
    private final File folder;
    private final File choiceFile;

    private volatile Map<String, Map<String, String>> languages = Map.of();
    /** normalized code (lower case, '_') -> real code */
    private volatile Map<String, String> index = Map.of();
    /** English strings straight from the jar: last-resort fallback. */
    private volatile Map<String, String> jarFallback = Map.of();

    private final Map<UUID, String> playerChoice = new ConcurrentHashMap<>();
    private volatile String consoleChoice;

    public LanguageManager(VillagerShop plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "language");
        this.choiceFile = new File(plugin.getDataFolder(), "playerlang.yml");
        Lang.init(this);
    }

    // ------------------------------------------------------------------ loading

    public synchronized void reload() {
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create " + folder.getPath());
        }

        // Copy bundled files on first start (never overwrite admin edits).
        for (String code : BUNDLED) {
            File target = new File(folder, code + ".yml");
            String res = RESOURCE_DIR + code + ".yml";
            if (!target.exists() && plugin.getResource(res) != null) {
                plugin.saveResource(res, false);
            }
        }

        Set<String> codes = new LinkedHashSet<>(BUNDLED);
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
        if (files != null) {
            Arrays.sort(files);
            for (File f : files) {
                String n = f.getName();
                codes.add(n.substring(0, n.length() - 4));
            }
        }

        Map<String, String> jarEn = readResource(FALLBACK);
        Map<String, Map<String, String>> loaded = new LinkedHashMap<>();
        for (String code : codes) {
            Map<String, String> merged = new HashMap<>(readResource(code)); // jar defaults
            File f = new File(folder, code + ".yml");
            if (f.isFile()) merged.putAll(readFile(f));                      // admin edits win
            if (!merged.isEmpty()) loaded.put(code, merged);
        }
        if (!loaded.containsKey(FALLBACK)) loaded.put(FALLBACK, jarEn);

        Map<String, String> idx = new HashMap<>();
        for (String code : loaded.keySet()) idx.put(normalize(code), code);

        this.jarFallback = jarEn;
        this.languages = loaded;
        this.index = idx;
        loadChoices();

        plugin.getLogger().info("Loaded " + loaded.size() + " language(s): " + String.join(", ", loaded.keySet()));
    }

    private Map<String, String> readResource(String code) {
        try (InputStream in = plugin.getResource(RESOURCE_DIR + code + ".yml")) {
            if (in == null) return Map.of();
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return flatten(YamlConfiguration.loadConfiguration(r));
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Could not read bundled language " + code + ": " + e.getMessage());
            return Map.of();
        }
    }

    private Map<String, String> readFile(File file) {
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return flatten(YamlConfiguration.loadConfiguration(r));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not read language file " + file.getName() + ": " + e.getMessage());
            return Map.of();
        }
    }

    private static Map<String, String> flatten(ConfigurationSection cfg) {
        Map<String, String> out = new HashMap<>();
        for (String key : cfg.getKeys(true)) {
            Object v = cfg.get(key);
            if (v == null || v instanceof ConfigurationSection) continue;
            out.put(key, String.valueOf(v));
        }
        return out;
    }

    // ------------------------------------------------------------------ text lookup

    public String raw(String code, String key) {
        Map<String, Map<String, String>> langs = languages;
        Map<String, String> m = langs.get(code);
        String v = m != null ? m.get(key) : null;
        if (v == null) {
            Map<String, String> en = langs.get(FALLBACK);
            v = en != null ? en.get(key) : null;
        }
        if (v == null) v = jarFallback.get(key);
        return v != null ? v : key;
    }

    /** Looks up {@code key}, translates '&' colour codes, then replaces {placeholders}. */
    public String format(String code, String key, Object... placeholders) {
        String text = ChatColor.translateAlternateColorCodes('&', raw(code, key));
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace("{" + placeholders[i] + "}", String.valueOf(placeholders[i + 1]));
        }
        return text;
    }

    // ------------------------------------------------------------------ language resolution

    /** The language code this sender currently sees (manual choice, else auto-detected). */
    public String codeFor(CommandSender sender) {
        String chosen = choiceOf(sender);
        if (chosen != null && languages.containsKey(chosen)) return chosen;
        return detect(sender);
    }

    /** True if the sender picked a language manually (i.e. is not on Auto). */
    public boolean hasManualChoice(CommandSender sender) {
        String chosen = choiceOf(sender);
        return chosen != null && languages.containsKey(chosen);
    }

    private String choiceOf(CommandSender sender) {
        if (sender instanceof Player p) return playerChoice.get(p.getUniqueId());
        return consoleChoice;
    }

    /** Auto-detection: client language for players, JVM/system language for the console. */
    public String detect(CommandSender sender) {
        Locale locale = (sender instanceof Player p) ? Platform.localeOf(p) : Locale.getDefault();
        String code = matchLocale(locale);
        return code != null ? code : FALLBACK;
    }

    /** Best matching installed language for a locale, or {@code null} if there is none. */
    private String matchLocale(Locale locale) {
        if (locale == null) return null;
        Map<String, String> idx = index;
        String lang = locale.getLanguage().toLowerCase(Locale.ROOT);
        String country = locale.getCountry().toLowerCase(Locale.ROOT);
        if (lang.isEmpty()) return null;

        if (lang.equals("zh")) {
            boolean traditional = locale.getScript().equalsIgnoreCase("Hant")
                    || country.equals("tw") || country.equals("hk") || country.equals("mo");
            String c = idx.get(traditional ? "zh_tw" : "zh_cn");
            if (c != null) return c;
        }

        if (!country.isEmpty()) {
            String exact = idx.get(lang + "_" + country);
            if (exact != null) return exact;
        }
        String plain = idx.get(lang);
        if (plain != null) return plain;

        for (Map.Entry<String, String> e : idx.entrySet()) {          // e.g. "pt" -> pt_BR
            if (e.getKey().startsWith(lang + "_")) return e.getValue();
        }
        return null;
    }

    /**
     * Parses what the user typed after {@code /shopkeep lang}.
     * @return {@link #AUTO}, an installed language code, or {@code null} if unknown
     */
    public String parse(String input) {
        if (input == null || input.isBlank()) return null;
        String n = normalize(input);
        if (n.equals(AUTO)) return AUTO;

        String direct = index.get(n);
        if (direct != null) return direct;

        String letters = letters(input);
        for (Map.Entry<String, Map<String, String>> e : languages.entrySet()) {
            if (letters.equals(letters(e.getValue().getOrDefault("meta.name", "")))
                    || letters.equals(letters(e.getValue().getOrDefault("meta.english-name", "")))) {
                return e.getKey();
            }
        }

        // "zh", "pt", "de_AT", "en-GB" ...
        return matchLocale(Locale.forLanguageTag(n.replace('_', '-')));
    }

    public void setChoice(CommandSender sender, String codeOrAuto) {
        boolean auto = codeOrAuto == null || codeOrAuto.equals(AUTO);
        if (sender instanceof Player p) {
            if (auto) playerChoice.remove(p.getUniqueId());
            else playerChoice.put(p.getUniqueId(), codeOrAuto);
        } else {
            consoleChoice = auto ? null : codeOrAuto;
        }
        saveChoices();
    }

    // ------------------------------------------------------------------ info helpers

    public List<String> codes() {
        return new ArrayList<>(languages.keySet());
    }

    public String nameOf(String code) {
        Map<String, String> m = languages.get(code);
        String n = m != null ? m.get("meta.name") : null;
        return n != null ? n : code;
    }

    /** "en (English), de (Deutsch), ..." */
    public String describeAll() {
        List<String> parts = new ArrayList<>();
        for (String code : languages.keySet()) parts.add(code + " (" + nameOf(code) + ")");
        return String.join(", ", parts);
    }

    private static String normalize(String s) {
        return s.trim().toLowerCase(Locale.ROOT).replace('-', '_');
    }

    private static String letters(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(c)) sb.append(c);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ persistence

    private void loadChoices() {
        playerChoice.clear();
        consoleChoice = null;
        if (!choiceFile.isFile()) return;

        YamlConfiguration y = YamlConfiguration.loadConfiguration(choiceFile);
        consoleChoice = y.getString("console");
        ConfigurationSection s = y.getConfigurationSection("players");
        if (s == null) return;
        for (String k : s.getKeys(false)) {
            String v = s.getString(k);
            if (v == null) continue;
            try {
                playerChoice.put(UUID.fromString(k), v);
            } catch (IllegalArgumentException ignored) {
                // not a UUID - skip
            }
        }
    }

    private synchronized void saveChoices() {
        YamlConfiguration y = new YamlConfiguration();
        if (consoleChoice != null) y.set("console", consoleChoice);
        for (Map.Entry<UUID, String> e : playerChoice.entrySet()) {
            y.set("players." + e.getKey(), e.getValue());
        }
        try {
            plugin.getDataFolder().mkdirs();
            y.save(choiceFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save " + choiceFile.getName() + ": " + e.getMessage());
        }
    }
}
