package tk.shanebee.hg.util;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import tk.shanebee.hg.data.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class BlockUtils {

    // Preset to empty lists, just in case
    private static Set<Material> BONUS_BLOCK_MATERIALS = Set.of();
    private static Set<Material> BREAKABLE_BLOCK_MATERIALS = Set.of();
    private static boolean BREAKABLE_BLOCK_ALL = false;

    /**
     * Setup the block sets.
     * <p>Should only be used internally</p>
     */
    public static void setupBuilder() {
        BONUS_BLOCK_MATERIALS = Collections.unmodifiableSet(setup(Config.bonusBlockTypes));

        for (String string : Config.blocks) {
            if (string.equalsIgnoreCase("all")) {
                BREAKABLE_BLOCK_ALL = true;
                return;
            }
        }
            BREAKABLE_BLOCK_MATERIALS = Collections.unmodifiableSet(setup(Config.blocks));
    }

    /**
     * Check if a block counts as a bonus chest
     *
     * @param block Block to check
     * @return True if block is a bonus chest
     */
    public static boolean isBonusBlock(Block block) {
        Material mat = block.getType();
        // No mater what is put in the config, a chest will never be a bonus block
        return mat != Material.CHEST && BONUS_BLOCK_MATERIALS.contains(mat);
    }

    /**
     * Check if a block is breakable/placeable
     *
     * @param block Block to check
     * @return True if block can be broken/placed
     */
    public static boolean isBreakableBlock(Block block) {
        return BREAKABLE_BLOCK_ALL || BREAKABLE_BLOCK_MATERIALS.contains(block.getType());
    }

    private static Set<Material> setup(List<String> materialStrings) {
        Set<Material> materialBuilder = new HashSet<>();

        // Build lookups once instead of scanning every Material / tag for every config line
        Map<String, Material> byName = null;
        Map<String, Tag<Material>> blockTags = null;

        boolean warnShulker = false;
        for (String materialString : materialStrings) {
            if (!materialString.contains("tag")) {
                if (materialString.equalsIgnoreCase("ALL")) {
                    materialBuilder.addAll(Arrays.asList(Material.values()));
                    continue;
                }
                if (byName == null) {
                    byName = new HashMap<>();
                    for (Material material : Material.values()) {
                        byName.put(material.name(), material);
                    }
                }
                String upper = materialString.toUpperCase(Locale.ROOT);
                Material match = byName.get(upper);
                if (match != null) {
                    materialBuilder.add(match);
                }
                // This is deprecated (on Nov 10/2020) and scheduled for removal in the future (use tags instead)
                else if (upper.equals("SHULKER_BOX")) {
                    for (Material material : byName.values()) {
                        if (material.name().contains("SHULKER_BOX")) {
                            materialBuilder.add(material);
                            warnShulker = true;
                        }
                    }
                }
            } else {
                if (blockTags == null) {
                    blockTags = new HashMap<>();
                    for (Tag<Material> tag : Bukkit.getTags("blocks", Material.class)) {
                        blockTags.put(tag.getKey().getKey().toLowerCase(Locale.ROOT), tag);
                    }
                }
                Tag<Material> tag = blockTags.get(materialString.toLowerCase(Locale.ROOT).replaceFirst("^tag:", ""));
                if (tag != null) {
                    materialBuilder.addAll(tag.getValues());
                } else {
                    Util.warning("Unknown tag: &c" + materialString);
                }
            }
        }
        if (warnShulker) {
            Util.warning("It appears you are using 'SHULKER_BOX' in your config (for either bonus blocks or breakable blocks)");
            Util.warning("This method is now deprecated and will be removed in the future");
            Util.warning("Instead use: 'tag:shulker_boxes'");
        }
        return materialBuilder;
    }

}
