package tk.shanebee.hg.util;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.jetbrains.annotations.NotNull;
import tk.shanebee.hg.HG;
import tk.shanebee.hg.data.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generalized utility class for shortcut methods
 */
@SuppressWarnings("WeakerAccess")
public class Util {

    private static final Logger LOGGER = Bukkit.getLogger();
    public static final BlockFace[] faces = new BlockFace[]{BlockFace.EAST, BlockFace.WEST, BlockFace.NORTH, BlockFace.SOUTH};
    private static final Pattern HEX_PATTERN = Pattern.compile("<#([A-Fa-f0-9]){6}>");

    /**
     * Log a message to console prefixed with the plugin's name
     *
     * @param s Message to log to console
     */
    public static void log(String s) {
        scm(Bukkit.getConsoleSender(), "&7[&3&lHungerGames&7] " + s);
    }

    /**
     * Log a formatted message to console prefixed with the plugin's name
     *
     * @param format  String format
     * @param objects Objects to go into format
     */
    public static void log(String format, Object... objects) {
        log(String.format(format, objects));
    }

    /**
     * Send a warning to console prefixed with the plugin's name
     *
     * @param warning Message to log to console
     */
    public static void warning(String warning) {
        if (warning.length() > 0) { // only send messages if its actually a message
            LOGGER.warning(getColString("&7[&e&lHungerGames&7] &eWARNING: " + warning));
        }
    }

    /**
     * Send a formatted warning to console prefixed with the plugin's name
     *
     * @param format  Message format to log to console
     * @param objects Objects to go in format
     */
    public static void warning(String format, Object... objects) {
        warning(String.format(format, objects));
    }

    /**
     * Send a debug message to console
     * <p>This will only send if 'debug' is enabled in config.yml</p>
     *
     * @param debug Debug message to log
     */
    public static void debug(String debug) {
        if (Config.debug) {
            log(debug);
        }
    }

    /**
     * Send a debug exception to console
     * <p>This will only send if 'debug' is enabled in config.yml</p>
     *
     * @param exception Exception to log
     */
    public static void debug(@NotNull Exception exception) {
        if (Config.debug) {
            LOGGER.log(Level.SEVERE, getColString("&7[&e&lHungerGames&7] &cERROR: (please report to dev):"));
            LOGGER.log(Level.SEVERE, exception.toString());
            for (StackTraceElement element : exception.getStackTrace()) {
                LOGGER.log(Level.SEVERE, getColString("  &7at &c" + element));
            }
        }
    }

    /**
     * Send a colored message to a player or console
     *
     * @param sender Receiver of message
     * @param s      Message to send
     */
    public static void scm(CommandSender sender, String s) {
        if (s.length() > 0) { // only send messages if its actually a message
            sender.sendMessage(getColString(s) + "\u00a7r");
        }
    }

    /**
     * Send a colored, formatted message to a player or console
     *
     * @param sender  Receiver of message
     * @param format  Formatted message to send
     * @param objects Objects in format
     */
    public static void scm(CommandSender sender, String format, Object... objects) {
        scm(sender, String.format(format, objects));
    }

    /**
     * Send a colored, prefixed message to a player or console
     *
     * @param sender  Receiver of message
     * @param message Message to send
     */
    public static void sendPrefixedMessage(CommandSender sender, String message) {
        if (message.length() > 0) { // only send messages if its actually a message
            scm(sender, HG.getPlugin().getLang().prefix + message);
        }
    }

    /**
     * Send a colored, prefixed, formatted message to a player or console
     *
     * @param sender  Receiver of message
     * @param format  Formatted message to send
     * @param objects Objects in format
     */
    public static void sendPrefixedMessage(CommandSender sender, String format, Object... objects) {
        sendPrefixedMessage(sender, String.format(format, objects));
    }

    /**
     * Broadcast a message prefixed with plugin name
     *
     * @param s Message to send
     */
    public static void broadcast(String s) {
        if (s.length() > 0) { // only send messages if its actually a message
            Bukkit.broadcastMessage(getColString(HG.getPlugin().getLang().prefix + " " + s));
        }
    }

    /**
     * Shortcut for adding color to a string
     *
     * @param string String including color codes
     * @return Formatted string
     */
    public static String getColString(String string) {
        Matcher matcher = HEX_PATTERN.matcher(string);
        if (matcher.find()) {
            StringBuilder sb = new StringBuilder(string.length() + 16);
            int last = 0;
            do {
                sb.append(string, last, matcher.start());
                sb.append(toLegacyHex(matcher.group().substring(2, matcher.group().length() - 1)));
                last = matcher.end();
            } while (matcher.find());
            sb.append(string, last, string.length());
            string = sb.toString();
        }
        return translateColorCodes(string);
    }

    /** Convert RRGGBB to the legacy section-sign hex format (\u00a7x\u00a7R\u00a7R\u00a7G\u00a7G\u00a7B\u00a7B) */
    private static String toLegacyHex(String hex) {
        StringBuilder sb = new StringBuilder(14).append('\u00a7').append('x');
        for (char c : hex.toCharArray()) {
            sb.append('\u00a7').append(c);
        }
        return sb.toString();
    }

    /** Replace '&' colour codes with section signs (same rules as ChatColor#translateAlternateColorCodes) */
    private static String translateColorCodes(String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx".indexOf(chars[i + 1]) > -1) {
                chars[i] = '\u00a7';
                chars[i + 1] = Character.toLowerCase(chars[i + 1]);
            }
        }
        return new String(chars);
    }

    /**
     * Check if a string is an Integer
     *
     * @param string String to get
     * @return True if string is an Integer
     */
    public static boolean isInt(String string) {
        try {
            Integer.parseInt(string);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isBool(String string) {
        return string.equalsIgnoreCase("true") || string.equalsIgnoreCase("false");
    }

    public static BlockFace getSignFace(BlockFace face) {
        switch (face) {
            case WEST:
                return BlockFace.SOUTH;
            case SOUTH:
                return BlockFace.EAST;
            case EAST:
                return BlockFace.NORTH;
            default:
                return BlockFace.WEST;
        }
    }

    /**
     * Clear the inventory of a player including equipment
     *
     * @param player Player to clear inventory
     */
    public static void clearInv(Player player) {
        player.getInventory().clear();
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);
        player.updateInventory();
    }

    /**
     * Convert a list of UUIDs to a string of player names
     *
     * @param uuid UUID list to convert
     * @return List<String></String> of player names
     */
    public static List<String> convertUUIDListToStringList(List<UUID> uuid) {
        List<String> winners = new ArrayList<>();
        for (UUID id : uuid) {
            winners.add(Objects.requireNonNull(Bukkit.getPlayer(id)).getName());
        }
        return winners;
    }

    public static String translateStop(List<String> win) {
        StringBuilder bc = null;
        int count = 0;
        for (String s : win) {
            count++;
            if (count == 1) bc = new StringBuilder(s);
            else if (count == win.size()) {
                bc.append(", and ").append(s);
            } else {
                bc.append(", ").append(s);
            }
        }
        if (bc != null)
            return bc.toString();
        else
            return "No one";
    }

    public static void shootFirework(Location l) {
        assert l.getWorld() != null;
        Firework fw = l.getWorld().spawn(l, Firework.class);
        FireworkMeta fm = fw.getFireworkMeta();
        List<Color> c = new ArrayList<>();
        c.add(Color.GREEN);
        c.add(Color.BLUE);
        FireworkEffect e = FireworkEffect.builder().flicker(true).withColor(c).withFade(c).with(Type.BALL_LARGE).trail(true).build();
        fm.addEffect(e);
        fm.setPower(2);
        fw.setFireworkMeta(fm);
    }

    /**
     * Check if a block is attached to (hangs off) a base block, e.g. a torch, sign, button, lever or ladder
     *
     * @param base     The block that may be holding the other block
     * @param attached The block that may be attached
     * @return True if {@code attached} is attached to {@code base}
     */
    public static boolean isAttached(Block base, Block attached) {
        if (attached.getType().isAir()) return false;
        BlockFace face = getAttachedFace(attached);
        return face != null && attached.getRelative(face).equals(base);
    }

    private static BlockFace getAttachedFace(Block block) {
        Material type = block.getType();
        BlockData data = block.getBlockData();

        // Buttons, levers, grindstones, ...
        if (data instanceof FaceAttachable faceAttachable) {
            return switch (faceAttachable.getAttachedFace()) {
                case FLOOR -> BlockFace.DOWN;
                case CEILING -> BlockFace.UP;
                case WALL -> data instanceof Directional directional ? directional.getFacing().getOppositeFace() : null;
            };
        }
        // Wall mounted blocks
        if (data instanceof Directional directional && (Tag.WALL_SIGNS.isTagged(type)
                || type == Material.WALL_TORCH || type == Material.REDSTONE_WALL_TORCH || type == Material.SOUL_WALL_TORCH
                || type == Material.LADDER || type == Material.TRIPWIRE_HOOK)) {
            return directional.getFacing().getOppositeFace();
        }
        // Floor mounted blocks
        if (Tag.STANDING_SIGNS.isTagged(type)
                || type == Material.TORCH || type == Material.REDSTONE_TORCH || type == Material.SOUL_TORCH) {
            return BlockFace.DOWN;
        }
        return null;
    }

    /**
     * Check if server is running a minimum Minecraft version
     *
     * @param major Major version to check (Most likely just going to be 1)
     * @param minor Minor version to check
     * @return True if running this version or higher
     */
    public static boolean isRunningMinecraft(int major, int minor) {
        return isRunningMinecraft(major, minor, 0);
    }

    /**
     * Check if server is running a minimum Minecraft version
     *
     * @param major    Major version to check (Most likely just going to be 1)
     * @param minor    Minor version to check
     * @param revision Revision to check
     * @return True if running this version or higher
     */
    public static boolean isRunningMinecraft(int major, int minor, int revision) {
        String[] version = Bukkit.getServer().getBukkitVersion().split("-")[0].split("\\.");
        int maj = parseIntOr(version, 0);
        int min = parseIntOr(version, 1);
        int rev = parseIntOr(version, 2);
        if (maj != major) return maj > major;
        if (min != minor) return min > minor;
        return rev >= revision;
    }

    private static int parseIntOr(String[] parts, int index) {
        if (index >= parts.length) return 0;
        try {
            return Integer.parseInt(parts[index]);
        } catch (NumberFormatException ignore) {
            return 0;
        }
    }

    /**
     * Check if a material is a wall sign
     *
     * @param item Material to check
     * @return True if material is a wall sign
     */
    public static boolean isWallSign(Material item) {
        return Tag.WALL_SIGNS.isTagged(item);
    }

    /**
     * Check if a method exists
     *
     * @param c              Class that contains this method
     * @param methodName     Method to check
     * @param parameterTypes Parameter types if the method contains any
     * @return True if this method exists
     */
    public static boolean methodExists(final Class<?> c, final String methodName, final Class<?>... parameterTypes) {
        try {
            c.getDeclaredMethod(methodName, parameterTypes);
            return true;
        } catch (final NoSuchMethodException | SecurityException e) {
            return false;
        }
    }

    /**
     * Check if a class exists
     *
     * @param className Class to check for existence
     * @return True if this class exists
     */
    public static boolean classExists(final String className) {
        try {
            Class.forName(className);
            return true;
        } catch (final ClassNotFoundException e) {
            return false;
        }
    }

}
