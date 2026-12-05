package tk.shanebee.hg.util;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Util for getting {@link PotionEffectType}
 */
public final class PotionEffectUtils {

    /** Old Bukkit / config names -> vanilla key */
    private static final Map<String, String> LEGACY = new HashMap<>();

    static {
        LEGACY.put("SLOW", "slowness");
        LEGACY.put("FAST_DIGGING", "haste");
        LEGACY.put("SLOW_DIGGING", "mining_fatigue");
        LEGACY.put("INCREASE_DAMAGE", "strength");
        LEGACY.put("HEAL", "instant_health");
        LEGACY.put("HARM", "instant_damage");
        LEGACY.put("JUMP", "jump_boost");
        LEGACY.put("CONFUSION", "nausea");
        LEGACY.put("DAMAGE_RESISTANCE", "resistance");
    }

    private PotionEffectUtils() {
    }

    /**
     * Get a PotionEffectType from a vanilla key (e.g. {@code speed}, {@code jump_boost})
     * with fallback to the old Bukkit names (e.g. {@code JUMP}, {@code HEAL})
     *
     * @param key Key for PotionEffectType
     * @return PotionEffectType (null if it does not exist)
     */
    @Nullable
    public static PotionEffectType get(String key) {
        String upper = key.trim().toUpperCase(Locale.ROOT);
        String vanilla = LEGACY.getOrDefault(upper, upper.toLowerCase(Locale.ROOT));
        NamespacedKey namespacedKey = NamespacedKey.fromString(vanilla);
        return namespacedKey == null ? null : Registry.MOB_EFFECT.get(namespacedKey);
    }

    /**
     * Get a PotionEffect from string
     * <p><b>Format:</b>
     * <br>POTION_EFFECT_TYPE:int(duration):int(amplifier)</p>
     *
     * @param data Data string for potion effect
     * @return New PotionEffect if checks passed
     */
    @Nullable
    public static PotionEffect getPotionEffect(String data) {
        String[] potionData = data.split(":");
        if (potionData.length == 3) {
            PotionEffectType type = get(potionData[0]);
            if (type == null) {
                potionWarning("Potion effect type not found: &c" + potionData[0].toUpperCase() + " &ein: &b" + data);
                return null;
            } else if (!Util.isInt(potionData[1])) {
                potionWarning("Potion duration incorrect format: &c" + potionData[1] + " &ein: &b" + data);
                return null;
            } else if (!Util.isInt(potionData[2])) {
                potionWarning("Potion amplifier incorrect format: &c" + potionData[2] + " &ein: &b" + data);
                return null;
            }
            int duration = Integer.parseInt(potionData[1]);
            int amplifier = Integer.parseInt(potionData[2]);
            return new PotionEffect(type, duration, amplifier);
        } else {
            potionWarning("Improper setup of potion: &c" + data);
            return null;
        }
    }

    private static void potionWarning(@Nullable String warning) {
        if (warning != null) Util.warning(warning);
        Util.warning("&r  - Check your configs");
        Util.warning("&r  - Proper example:");
        Util.warning("      &bpotion:POTION_EFFECT_TYPE:DURATION_IN_TICKS:LEVEL");
        Util.warning("      &bpotion:HEAL:200:1");
    }

    public static void deprecationWarning(String data) {
        if (data.contains("potion:")) {
            Util.warning("&c'potion:'&e has been changed to &a'potion-type:'&e please update your configs. Found: &7" + data);
        }
    }

}
