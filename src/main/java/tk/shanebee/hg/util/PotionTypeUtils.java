package tk.shanebee.hg.util;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Util for resolving {@link PotionType} from config strings.
 * <p>Since 1.20.5 "long" and "strong" variants are their own {@link PotionType}s
 * (e.g. {@code long_swiftness}), so everything here resolves through the registry.
 * Old Bukkit names (JUMP, SPEED, INSTANT_HEAL, ...) are still accepted for existing configs.</p>
 */
public final class PotionTypeUtils {

    /** Old Bukkit / config names -> vanilla key */
    private static final Map<String, String> LEGACY = new HashMap<>();

    static {
        LEGACY.put("JUMP", "leaping");
        LEGACY.put("SPEED", "swiftness");
        LEGACY.put("INSTANT_HEAL", "healing");
        LEGACY.put("INSTANT_DAMAGE", "harming");
        LEGACY.put("REGEN", "regeneration");
    }

    private PotionTypeUtils() {
    }

    /**
     * Get a PotionType from a vanilla key or legacy Bukkit name (no long/strong handling)
     *
     * @param key Name of the potion type, e.g. {@code SWIFTNESS}, {@code SPEED} or {@code long_swiftness}
     * @return PotionType (null if it does not exist)
     */
    @Nullable
    public static PotionType get(String key) {
        String upper = key.trim().toUpperCase(Locale.ROOT);
        String vanilla = LEGACY.getOrDefault(upper, upper.toLowerCase(Locale.ROOT));
        NamespacedKey namespacedKey = NamespacedKey.fromString(vanilla);
        return namespacedKey == null ? null : Registry.POTION.get(namespacedKey);
    }

    /**
     * Get PotionType from a String
     * <p><b>Formats:</b>
     * <br>POTION-TYPE (optional start with 'LONG_' or 'STRONG_')
     * <br>POTION-TYPE:boolean(strong):boolean(extended)</p>
     *
     * @param data data string of potion type
     * @return PotionType if checks passed
     */
    @Nullable
    public static PotionType getPotionType(String data) {
        String[] parts = data.split(":");
        if (parts.length == 1) {
            String name = parts[0].toUpperCase(Locale.ROOT);
            boolean strong = name.startsWith("STRONG_");
            boolean extended = name.startsWith("LONG_");
            String base = name.replace("STRONG_", "").replace("LONG_", "");
            return resolve(base, strong, extended, data);
        } else if (parts.length == 3) {
            if (!Util.isBool(parts[1])) {
                potionTypeWarning("Not a valid boolean: &c" + parts[1].toUpperCase(Locale.ROOT) + " &ein: &b" + data);
                return null;
            } else if (!Util.isBool(parts[2])) {
                potionTypeWarning("Not a valid boolean: &c" + parts[2].toUpperCase(Locale.ROOT) + " &ein: &b" + data);
                return null;
            }
            boolean upgraded = Boolean.parseBoolean(parts[1]);
            boolean extended = Boolean.parseBoolean(parts[2]);
            if (upgraded && extended) {
                Util.warning("Potion can not be both upgraded and extended in: &b" + data);
                return null;
            }
            return resolve(parts[0], upgraded, extended, data);
        }
        potionTypeWarning("Improper setup of potion-data: &c" + data);
        return null;
    }

    @Nullable
    private static PotionType resolve(String base, boolean strong, boolean extended, String data) {
        PotionType baseType = get(base);
        if (baseType == null) {
            potionTypeWarning("Potion base type not found: &c" + base.toUpperCase(Locale.ROOT) + " &ein: &b" + data);
            return null;
        }
        if (!strong && !extended) return baseType;

        String prefix = strong ? "strong_" : "long_";
        NamespacedKey baseKey = baseType.getKey();
        PotionType variant = Registry.POTION.get(new NamespacedKey(baseKey.getNamespace(), prefix + baseKey.getKey()));
        if (variant == null) {
            Util.warning("Potion can not be " + (strong ? "upgraded" : "extended") + ": &b" + data);
        }
        return variant;
    }

    private static void potionTypeWarning(String warning) {
        Util.warning(warning);
        Util.warning("&r  - Check your configs");
        Util.warning("&r  - Proper examples:");
        Util.warning("      &bpotion-base:turtle_master");
        Util.warning("      &bpotion-base:LONG_TURTLE_MASTER");
        Util.warning("      &bpotion-base:turtle_master:true:false");
    }

}
