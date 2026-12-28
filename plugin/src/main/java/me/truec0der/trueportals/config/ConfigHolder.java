package me.truec0der.trueportals.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public abstract class ConfigHolder {
    private final Path file;
    protected final YamlConfiguration config = new YamlConfiguration();
    private boolean defaultsAdded;

    protected ConfigHolder(Path file) {
        this.file = file;
        config.options().parseComments(true);
        try {
            config.load(file.toFile());
        } catch (IOException | InvalidConfigurationException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
    }

    protected ConfigHolder(Plugin plugin, String file, String fallback) {
        this.file = plugin.getDataFolder().toPath().resolve(file);
        config.options().parseComments(true);
        try {
            var stream = plugin.getResource(file);
            if (stream == null) stream = plugin.getResource(fallback);
            if (stream == null) throw new IOException("Missing default resource " + fallback);

            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                if (Files.notExists(this.file)) {
                    config.load(reader);
                    defaultsAdded = true;
                    return;
                }
                config.load(this.file.toFile());
                var defaults = new YamlConfiguration();
                defaults.load(reader);
                mergeDefaults(defaults);
            }
        } catch (IOException | InvalidConfigurationException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
    }

    private void mergeDefaults(YamlConfiguration defaults) {
        for (String key : defaults.getKeys(true)) {
            if (!config.contains(key)) {
                if (defaults.isConfigurationSection(key)) continue;
                config.set(key, defaults.get(key));
                defaultsAdded = true;
            } else if (defaults.isConfigurationSection(key) != config.isConfigurationSection(key)
                    || defaults.isBoolean(key) && !config.isBoolean(key)
                    || defaults.isString(key) && !config.isString(key)) {
                throw new IllegalArgumentException(file + ": Invalid value for '" + key + "'");
            }
        }
    }

    final void saveDefaults() {
        if (!defaultsAdded) return;
        try {
            save();
        } catch (IOException e) {
            throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
        }
    }

    protected final void save() throws IOException {
        Path directory = file.toAbsolutePath().getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "config-", ".tmp");
        try {
            config.save(temporary.toFile());
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            defaultsAdded = false;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
