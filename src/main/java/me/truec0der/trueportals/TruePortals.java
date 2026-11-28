package me.truec0der.trueportals;

import me.truec0der.trueportals.command.CommandHandler;
import me.truec0der.trueportals.config.PortalPresets;
import me.truec0der.trueportals.config.configs.LangConfig;
import me.truec0der.trueportals.config.configs.MainConfig;
import me.truec0der.trueportals.impl.service.plugin.PluginReloadServiceImpl;
import me.truec0der.trueportals.impl.service.plugin.PluginUpdateServiceImpl;
import me.truec0der.trueportals.impl.service.portal.PortalServiceImpl;
import me.truec0der.trueportals.instruction.InstructionExecutor;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.instruction.InstructionRegistry;
import me.truec0der.trueportals.interfaces.service.plugin.PluginReloadService;
import me.truec0der.trueportals.interfaces.service.plugin.PluginUpdateService;
import me.truec0der.trueportals.interfaces.service.portal.PortalService;
import me.truec0der.trueportals.listener.PortalActivateListener;
import me.truec0der.trueportals.listener.PortalEnterListener;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class TruePortals extends JavaPlugin {
    private PluginReloadService pluginReloadService;
    private PortalService portalService;
    private PortalPresets presets;
    private MainConfig mainConfig;
    private LangConfig langConfig;

    @Override
    public void onEnable() {
        initConfig();
        initPluginUpdateService();
        initPreset();
        initService();
        initCommand();
        initListener();
        initMetrics();

        getLogger().info("Plugin enabled!");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);

        getLogger().info("Plugin disabled!");
    }

    private void initConfig() {
        mainConfig = new MainConfig(this, new File(this.getDataFolder().getPath()), "config.yml");
        langConfig = new LangConfig(this, new File(this.getDataFolder().getPath()), String.format("messages/lang_%s.yml", mainConfig.getLocale()), "messages/lang_en.yml");
    }

    private void initPluginUpdateService() {
        String destinationPath = Paths.get(getDataFolder().getAbsolutePath()).getParent().toString();
        String[] destinationPathSplit = getFile().getPath().split("/");
        String destinationName = destinationPathSplit[destinationPathSplit.length - 1];

        PluginUpdateService pluginUpdateService = new PluginUpdateServiceImpl("https://truec0der.github.io/plugin/truePortals.json", destinationPath, destinationName, langConfig);
        if (mainConfig.isUpdateCheck())
            pluginUpdateService.handleCheck(getDescription().getVersion(), mainConfig.isUpdateAuto());
    }

    private void initPreset() {
        var portalDirectory = getDataFolder().toPath().resolve("portal");
        if (Files.notExists(portalDirectory)) {
            saveResource("portal/nether.yml", false);
            saveResource("portal/end.yml", false);
        }

        InstructionParser parser = new InstructionParser(new InstructionRegistry());
        presets = new PortalPresets(portalDirectory, parser);
        presets.reload();
    }

    private void initService() {
        pluginReloadService = new PluginReloadServiceImpl(mainConfig, langConfig, presets);
        portalService = new PortalServiceImpl(mainConfig, presets, new InstructionExecutor());
    }

    private void initCommand() {
        CommandHandler handler = new CommandHandler(pluginReloadService, langConfig, presets);
        var command = getCommand("trueportals");
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    private void initListener() {
        getServer().getPluginManager().registerEvents(new PortalEnterListener(portalService), this);
        getServer().getPluginManager().registerEvents(new PortalActivateListener(portalService), this);
    }

    private void initMetrics() {
        int pluginId = 20857;
        Metrics metrics = new Metrics(this, pluginId);

        metrics.addCustomChart(new SimplePie("locale", () -> mainConfig.getLocale()));
        metrics.addCustomChart(new SimplePie("update_check", () -> String.valueOf(mainConfig.isUpdateCheck())));
        metrics.addCustomChart(new SimplePie("auto_update", () -> String.valueOf(mainConfig.isUpdateAuto())));
    }
}
