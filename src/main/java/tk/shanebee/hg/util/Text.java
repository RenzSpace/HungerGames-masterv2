package tk.shanebee.hg.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import tk.shanebee.hg.HG;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Text {

    // Parses the section-sign colour codes (including the 6-digit hex form) produced by Util#getColString
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    /**
     * Get a Component with colors applied
     *
     * @param message Message to translate with colors
     * @return new Component with colors
     */
    public static Component message(@NotNull String message) {
        return LEGACY.deserialize(Util.getColString(message));
    }

    /**
     * Create a clickable message with a hover message
     * <p>Clicking the message will run a command</p>
     *
     * @param message Message to be clicked
     * @param command Command to run when clicked
     * @param hover   Consumer to add lines to the hover message
     * @return new clickable Component
     */
    public static Component clickableCommand(@NotNull String message, @NotNull String command, Consumer<List<String>> hover) {
        Component msg = message(message).clickEvent(ClickEvent.runCommand(command));
        if (hover != null) {
            List<String> hovers = new ArrayList<>();
            hover.accept(hovers);
            TextComponent.Builder lines = Component.text();
            for (int i = 0; i < hovers.size(); i++) {
                lines.append(message(hovers.get(i)));
                if (i < hovers.size() - 1) lines.append(Component.newline());
            }
            msg = msg.hoverEvent(HoverEvent.showText(lines.build()));
        }
        return msg;
    }

    /**
     * Send a Component message to a player/console
     * <p>Message will be prefixed with the hunger games prefix</p>
     *
     * @param sender Whom to send message to
     * @param msgs   Messages to send
     */
    public static void sendMessage(CommandSender sender, Component... msgs) {
        TextComponent.Builder out = Component.text();
        out.append(message(HG.getPlugin().getLang().prefix));
        for (Component msg : msgs) {
            out.append(msg);
        }
        sender.sendMessage(out.build());
    }
}
