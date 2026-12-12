package me.truec0der.trueportals.config;

import lombok.Getter;
import org.bukkit.plugin.Plugin;

@Getter
public final class LangConfig extends ConfigHolder {
    private final String notPerms;
    private final String needCorrectArgs;
    private final String updateNotify;
    private final String updateNotifyFailed;
    private final String updateVersionInfoLine;
    private final String updateAction;
    private final String updateActionFailed;
    private final String helpInfo;
    private final String reloadInfo;
    private final String noPresets;
    private final String noPresetGroups;
    private final String groupEnabled;
    private final String groupDisabled;

    public String getGroupStatus(boolean enabled) {
        return enabled ? groupEnabled : groupDisabled;
    }

    public String getPresetGuide(String key) {
        return config.getString("preset-guide." + key);
    }

    public String getPresetInfo(String key) {
        return config.getString("preset-info." + key);
    }

    public String getPresetSeparator() {
        return config.getString("preset-info.preset-separator", "<#A55AE3>|");
    }

    public LangConfig(Plugin plugin, String locale) {
        super(plugin, "messages/lang_" + locale + ".yml", "messages/lang_en.yml");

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
