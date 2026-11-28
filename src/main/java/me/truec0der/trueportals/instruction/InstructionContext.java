package me.truec0der.trueportals.instruction;

import lombok.Getter;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class InstructionContext {
    @Getter
    private final Entity entity;
    private final Runnable cancelEvent;

    public InstructionContext(Entity entity, Runnable cancelEvent) {
        this.entity = entity;
        this.cancelEvent = cancelEvent;
    }

    public Player getPlayer() {
        return entity instanceof Player player ? player : null;
    }

    public String resolvePlaceholders(String text) {
        Player player = getPlayer();
        if (player == null || text.indexOf('%') == -1) return text;

        String resolved = text.replace("%player_name%", player.getName())
                .replace("%player_uuid%", player.getUniqueId().toString())
                .replace("%player_world%", player.getWorld().getName());
        if (resolved.indexOf('%') != -1 && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return PlaceholderAPI.setPlaceholders(player, resolved);
        }
        return resolved;
    }

    public void cancelOriginalEvent() {
        cancelEvent.run();
    }
}
