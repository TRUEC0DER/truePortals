package me.truec0der.trueportals.placeholder;

import lombok.experimental.UtilityClass;
import me.clip.placeholderapi.PlaceholderAPI;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@UtilityClass
public class PlaceholderResolver {
    public String resolve(String text, InstructionContext context) {
        if (text.indexOf('%') == -1) return text;

        String resolved = text.replace("%portal_id%", context.portal().id())
                .replace("%portal_type%", context.portal().type().name())
                .replace("%portal_trigger%", context.trigger().key());

        Player player = context.getPlayer();
        if (player == null || resolved.indexOf('%') == -1) return resolved;

        resolved = resolved.replace("%player_name%", player.getName())
                .replace("%player_uuid%", player.getUniqueId().toString())
                .replace("%player_world%", player.getWorld().getName());

        if (resolved.contains("%player_x%") || resolved.contains("%player_y%") || resolved.contains("%player_z%")) {
            Location location = player.getLocation();
            resolved = resolved.replace("%player_x%", Integer.toString(location.getBlockX()))
                    .replace("%player_y%", Integer.toString(location.getBlockY()))
                    .replace("%player_z%", Integer.toString(location.getBlockZ()));
        }

        if (resolved.indexOf('%') != -1 && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return PlaceholderAPI.setPlaceholders(player, resolved);
        }
        return resolved;
    }
}
