package me.truec0der.trueportals.portal;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.Portal;
import me.truec0der.trueportals.api.portal.PortalDefinition;
import me.truec0der.trueportals.api.portal.PortalRegistry;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.portal.preset.PortalPresetRegistry;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public final class DefaultPortalRegistry implements PortalRegistry, Listener {
    private final Plugin plugin;
    private final ReloadService settings;

    private void checkAccess() {
        if (!plugin.getServer().isPrimaryThread()) {
            throw new IllegalStateException("Use the portal registry on the server thread");
        }
        if (!plugin.isEnabled() || settings.current() == null) {
            throw new IllegalStateException("truePortals is not enabled");
        }
    }

    private PortalPresetRegistry presets() {
        checkAccess();
        return settings.current().presets();
    }

    @Override
    public void register(Plugin owner, PortalDefinition portal) {
        checkAccess();
        settings.register(owner, portal);
    }

    @Override
    public boolean unregister(Plugin owner, String id) {
        checkAccess();
        return settings.unregister(owner, id);
    }

    @Override
    public void unregisterAll(Plugin owner) {
        checkAccess();
        settings.unregisterAll(owner);
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (event.getPlugin() != plugin) settings.unregisterAll(event.getPlugin());
    }

    @Override
    public Portal getPortal(String id) {
        return presets().find(id);
    }

    @Override
    public List<Portal> getPortals() {
        return List.copyOf(presets().getAll());
    }

    @Override
    public List<Portal> getPortals(PortalType type) {
        return getPortals().stream().filter(portal -> portal.type() == type).toList();
    }

    @Override
    public List<Portal> getPortals(Location location) {
        var registry = presets();
        var world = location.getWorld();
        if (world == null) return List.of();
        return registry.regions(world.getName()).stream()
                .filter(portal -> portal.region().contains(location))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public void setGroupEnabled(String portal, PortalTrigger trigger, String group, boolean enabled) {
        checkAccess();
        settings.changeGroup(portal, trigger, group, enabled ? "enable" : "disable");
    }

    @Override
    public boolean toggleGroup(String portal, PortalTrigger trigger, String group) {
        checkAccess();
        return settings.changeGroup(portal, trigger, group, "toggle");
    }
}
