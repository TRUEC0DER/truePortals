package me.truec0der.trueportals;

import me.truec0der.trueportals.command.CommandHandler;
import me.truec0der.trueportals.config.MainConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.DefaultInstructionRegistry;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.instruction.action.SendServerAction;
import me.truec0der.trueportals.portal.DefaultPortalRegistry;
import me.truec0der.trueportals.portal.PortalScheduler;
import me.truec0der.trueportals.portal.PortalService;
import me.truec0der.trueportals.portal.listener.PortalActivateListener;
import me.truec0der.trueportals.portal.listener.PortalEnterListener;
import me.truec0der.trueportals.portal.region.RegionListener;
import me.truec0der.trueportals.update.PluginUpdateService;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class TruePortals extends JavaPlugin {
    private ReloadService settings;
    private DefaultPortalRegistry registry;

    @Override
    public void onLoad() {
        var instructions = new DefaultInstructionRegistry(this);
        settings = new ReloadService(this, new InstructionParser(instructions), new PortalScheduler(this));
        registry = new DefaultPortalRegistry(this, settings);
        TruePortalsAPI.initialize(registry, instructions);
    }

    @Override
    public void onEnable() {
        settings.reload();
        getServer().getMessenger().registerOutgoingPluginChannel(this, SendServerAction.CHANNEL);

        initCommands();
        initListeners();
        initMetrics();

        MainConfig main = settings.current().main();
        if (main.isUpdateCheck()) {
            new PluginUpdateService(this, settings).check(getFile().toPath(), main.isUpdateAuto());
        }
        getLogger().info("Plugin enabled!");
    }

    @Override
    public void onDisable() {
        if (settings != null) settings.getScheduler().clear();
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, SendServerAction.CHANNEL);
        TruePortalsAPI.clear();
        HandlerList.unregisterAll(this);
        getLogger().info("Plugin disabled!");
    }

    private void initCommands() {
        CommandHandler handler = new CommandHandler(settings);
        var command = getCommand("trueportals");
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    private void initListeners() {
        PortalService portals = new PortalService(settings);
        var manager = getServer().getPluginManager();
        manager.registerEvents(registry, this);
        manager.registerEvents(new PortalEnterListener(portals), this);
        manager.registerEvents(new PortalActivateListener(portals), this);
        manager.registerEvents(new RegionListener(this, settings, portals), this);
    }

    private void initMetrics() {
        Metrics metrics = new Metrics(this, 20857);
        metrics.addCustomChart(new SimplePie("locale", () -> settings.current().main().getLocale()));
        metrics.addCustomChart(new SimplePie("update_check", () -> String.valueOf(settings.current().main().isUpdateCheck())));
        metrics.addCustomChart(new SimplePie("auto_update", () -> String.valueOf(settings.current().main().isUpdateAuto())));
    }
}
