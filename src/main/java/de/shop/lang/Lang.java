package de.shop.lang;

import org.bukkit.command.CommandSender;

/**
 * Short static facade around {@link LanguageManager}.
 *
 * <pre>
 *   Lang.send(player, "command.created");
 *   Lang.send(player, "command.moved", "name", shopName);
 *   String title = Lang.tr(player, "gui.close");
 * </pre>
 *
 * Placeholders are passed as alternating key / value pairs and replace {key} in the text.
 */
public final class Lang {

    private static volatile LanguageManager manager;

    private Lang() {}

    static void init(LanguageManager m) {
        manager = m;
    }

    public static LanguageManager manager() {
        return manager;
    }

    /** Translated, colour-translated text in the language of {@code receiver}. */
    public static String tr(CommandSender receiver, String key, Object... placeholders) {
        LanguageManager m = manager;
        if (m == null) return key;
        return m.format(m.codeFor(receiver), key, placeholders);
    }

    /** Sends a translated message to {@code receiver}. */
    public static void send(CommandSender receiver, String key, Object... placeholders) {
        receiver.sendMessage(tr(receiver, key, placeholders));
    }
}
