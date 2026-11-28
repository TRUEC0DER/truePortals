package me.truec0der.trueportals.config.configs;

import lombok.Getter;
import me.truec0der.trueportals.config.ConfigHolder;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;

@Getter
public class LangConfig extends ConfigHolder {
    private String notPerms;
    private String needCorrectArgs;
    private String updateNotify;
    private String updateNotifyFailed;
    private String updateVersionInfoLine;
    private String updateAction;
    private String updateActionFailed;
    private String helpInfo;
    private String reloadInfo;
    private String noPresets;
    private String noPresetGroups;
    private String groupEnabled;
    private String groupDisabled;

    public String getGroupStatus(boolean enabled) {
        return enabled ? groupEnabled : groupDisabled;
    }

    public String getPresetGuide(String key) {
        return getConfig().getString("preset-guide." + key);
    }

    public String getPresetInfo(String key) {
        return getConfig().getString("preset-info." + key);
    }

    public String getPresetSeparator() {
        return getConfig().getString("preset-info.preset-separator", "<#A55AE3>|");
    }

    public LangConfig(Plugin plugin, File filePath, String file, String defaultFile) {
        super(plugin, filePath, file, defaultFile);
        loadAndSave();
        init();
    }

    @Override
    public void init() {
        YamlConfiguration config = this.getConfig();

        notPerms = config.getString("not-perms");
        needCorrectArgs = config.getString("need-correct-args");
        updateNotify = config.getString("update.notify.info");
        updateNotifyFailed = config.getString("update.notify.failed");
        updateVersionInfoLine = config.getString("update.version.info.line");
        updateAction = config.getString("update.action.info");
        updateActionFailed = config.getString("update.action.failed");

        helpInfo = config.getString("command-help");
        reloadInfo = config.getString("reload.info");
        noPresets = config.getString("preset-commands.empty");
        noPresetGroups = config.getString("preset-commands.no-groups");
        groupEnabled = config.getString("preset-commands.enabled");
        groupDisabled = config.getString("preset-commands.disabled");
    }
}
