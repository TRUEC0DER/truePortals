package me.truec0der.trueportals.config;

import lombok.Getter;
import org.bukkit.plugin.Plugin;

@Getter
public final class MainConfig extends ConfigHolder {
    private final String locale;
    private final int portalsPerPage;
    private final boolean updateCheck;
    private final boolean updateAuto;
    private final boolean worksPlayers;
    private final boolean worksEntities;

    public MainConfig(Plugin plugin) {
        super(plugin, "config.yml", "config.yml");
        locale = config.getString("locale");
        if (locale == null || !locale.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("config.yml: Invalid locale");
        }
        if (!(config.get("portals-per-page") instanceof Integer limit) || limit < 1) {
            throw new IllegalArgumentException("config.yml: portals-per-page must be a positive integer");
        }
        portalsPerPage = limit;
        updateCheck = config.getBoolean("update.check");
        updateAuto = config.getBoolean("update.auto");
        worksPlayers = config.getBoolean("works.players");
        worksEntities = config.getBoolean("works.entities");
    }
}
