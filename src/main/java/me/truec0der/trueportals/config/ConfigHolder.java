package me.truec0der.trueportals.config;

import lombok.Getter;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public abstract class ConfigHolder {
    private final Plugin plugin;
    private final File filePath;
    private String file;
    private String defaultFile;
    private File configFile;
    @Getter
    private YamlConfiguration config;

    protected ConfigHolder(File configFile) {
        this(null, configFile.getAbsoluteFile().getParentFile(), configFile.getName());
        this.configFile = configFile;
    }

    public ConfigHolder(Plugin plugin, File filePath, String file) {
        this.plugin = plugin;
        this.filePath = filePath;
        this.file = file;
    }

    public ConfigHolder(Plugin plugin, File filePath, String file, String defaultFile) {
        this.plugin = plugin;
        this.filePath = filePath;
        this.file = file;
        this.defaultFile = defaultFile;
    }

    public void save() {
        try {
            saveChecked();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected final void saveChecked() throws IOException {
        if (plugin != null) {
            config.save(configFile);
            return;
        }

        Path target = configFile.toPath().toAbsolutePath();
        Path parent = target.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "config-", ".tmp");
        try {
            config.save(temporary.toFile());
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public void load() {
        if (plugin == null) {
            YamlConfiguration loaded = new YamlConfiguration();
            loaded.options().parseComments(true);
            try {
                loaded.load(configFile);
            } catch (IOException | InvalidConfigurationException e) {
                throw new IllegalArgumentException(e.getMessage(), e);
            }
            config = loaded;
        } else if (defaultFile == null) {
            load(filePath, file);
        } else {
            load(filePath, file, defaultFile);
        }
    }

    public void loadAndSave() {
        load();
        save();
    }

    public void reload() {
        load();
        if (plugin != null) save();
        init();
    }

    public void reload(String file, String defaultFile) {
        this.file = file;
        this.defaultFile = defaultFile;

        loadAndSave();
        init();
    }

    private void load(File filePath, String file) {
        File configFile = new File(filePath, file);

        if (!configFile.exists()) {
            this.plugin.saveResource(file, false);
        }

        this.configFile = configFile;
        this.config = YamlConfiguration.loadConfiguration(configFile);

        copyDefaults(config, file);
    }

    private void load(File filePath, String file, String defaultFile) {
        File configFile = new File(filePath, file);

        InputStream resourcePath = plugin.getResource(defaultFile);

        String resultFile = (resourcePath != null) ? file : defaultFile;
        File resultConfigFile = new File(filePath, resultFile);

        if (!configFile.exists()) {
            configFile = (resourcePath != null) ? configFile : new File(filePath, defaultFile);
        }

        this.configFile = configFile;
        this.config = YamlConfiguration.loadConfiguration(configFile);

        if (!resultConfigFile.exists()) this.plugin.saveResource(resultFile, false);

        copyDefaults(config, resultFile);
    }

    private void copyDefaults(YamlConfiguration config, String file) {
        try (InputStream defaultSettingsStream = plugin.getResource(file);
             InputStreamReader reader = new InputStreamReader(defaultSettingsStream)) {

            YamlConfiguration defaultSettings = YamlConfiguration.loadConfiguration(reader);

            defaultSettings.getKeys(false).stream()
                    .filter(key -> !config.contains(key))
                    .forEach(key -> config.set(key, defaultSettings.get(key)));

            save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public abstract void init();
}
