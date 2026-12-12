package me.truec0der.trueportals;

import me.truec0der.trueportals.command.CommandHandler;
import me.truec0der.trueportals.config.MainConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.instruction.InstructionRegistry;
import me.truec0der.trueportals.impl.service.portal.PortalServiceImpl;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import me.truec0der.trueportals.listener.PortalActivateListener;
import me.truec0der.trueportals.listener.PortalEnterListener;
import me.truec0der.trueportals.impl.service.plugin.PluginUpdateServiceImpl;
import me.truec0der.trueportals.interfaces.service.plugin.PluginUpdateService;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class TruePortals extends JavaPlugin {
    @Override
    public void onEnable() {
        InstructionRegistry instructions = new InstructionRegistry();
        InstructionExecutor executor = new InstructionExecutor();
        ReloadService settings = new ReloadService(this, new InstructionParser(instructions));
        settings.reload();

        PortalService portals = new PortalServiceImpl(settings, executor);
        initCommands(settings);
        initListeners(portals);
        initMetrics(settings);

        MainConfig main = settings.current().main();
        if (main.isUpdateCheck()) {
            PluginUpdateService updates = new PluginUpdateServiceImpl("https://truec0der.github.io/plugin/truePortals.json",
                    getDataFolder().getParent(), getFile().getName(), settings.current().lang());
            updates.handleCheck(getDescription().getVersion(), main.isUpdateAuto());
        }
        getLogger().info("Plugin enabled!");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        getLogger().info("Plugin disabled!");
    }

    private void initCommands(ReloadService settings) {
        CommandHandler handler = new CommandHandler(settings);
        var command = getCommand("trueportals");
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    private void initListeners(PortalService portals) {
        var manager = getServer().getPluginManager();
        manager.registerEvents(new PortalEnterListener(portals), this);
        manager.registerEvents(new PortalActivateListener(portals), this);
    }

    private void initMetrics(ReloadService settings) {
        Metrics metrics = new Metrics(this, 20857);
        metrics.addCustomChart(new SimplePie("locale", () -> settings.current().main().getLocale()));
        metrics.addCustomChart(new SimplePie("update_check", () -> String.valueOf(settings.current().main().isUpdateCheck())));
        metrics.addCustomChart(new SimplePie("auto_update", () -> String.valueOf(settings.current().main().isUpdateAuto())));
    }
}
