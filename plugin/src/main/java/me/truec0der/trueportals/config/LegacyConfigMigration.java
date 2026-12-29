package me.truec0der.trueportals.config;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.api.portal.PortalType;
import me.truec0der.trueportals.instruction.InstructionParser;
import me.truec0der.trueportals.portal.preset.PortalPresetConfig;
import me.truec0der.trueportals.portal.preset.PortalPresetRegistry;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
final class LegacyConfigMigration {
    private static final List<String> SECTIONS = List.of("portals", "activation", "destinations");

    private final Plugin plugin;
    private final InstructionParser parser;
    private final MainConfig main;
    private final LangConfig lang;

    void migrate() {
        if (SECTIONS.stream().noneMatch(main.config::contains)) return;
        for (String section : SECTIONS) {
            if (main.config.contains(section) && !main.config.isConfigurationSection(section)) {
                throw new IllegalArgumentException("config.yml: Expected a section at " + section);
            }
        }

        Path data = plugin.getDataFolder().toPath();
        Path portal = data.resolve("portal");
        Path messages = data.resolve("messages/lang_" + main.getLocale() + ".yml");
        Map<Path, Path> pending = new LinkedHashMap<>();
        try {
            try {
                prepare(portal, pending);
                Path backup = backup(data, messages);
                plugin.getLogger().info("Migrating legacy portal settings. Original files: " + backup);
                install(portal, pending, messages, backup);
            } finally {
                for (Path file : pending.values()) Files.deleteIfExists(file);
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Portal migration failed: " + e.getMessage(), e);
        }
        plugin.getLogger().info("Migrated legacy portal settings to " + portal);
    }

    private void prepare(Path portal, Map<Path, Path> pending) throws IOException {
        var existing = Files.exists(portal) ? new PortalPresetRegistry(portal, parser) : null;
        for (String id : List.of("nether", "end")) {
            PortalType type = id.equals("nether") ? PortalType.NETHER : PortalType.THE_END;
            var current = existing == null ? null : existing.vanilla(type);
            if (current != null) {
                plugin.getLogger().warning("Keeping existing preset " + current.id() + " for " + type);
                continue;
            }

            Path target = portal.resolve(id + ".yml");
            if (Files.exists(target)) throw new IOException(target + " is used by a different portal type");
            Path file = Files.createTempFile(portal.getParent(), id + "-", ".yml");
            pending.put(target, file);
            preset(id, type).save(file.toFile());
            new PortalPresetConfig(file, parser);
        }

        if (existing == null) {
            Path example = Files.createTempFile(portal.getParent(), "region-", ".tmp");
            pending.put(portal.resolve("region.yml.example"), example);
            try (var stream = plugin.getResource("portal/region.yml.example")) {
                if (stream == null) throw new IOException("Missing region.yml.example");
                Files.copy(stream, example, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private Path backup(Path data, Path messages) throws IOException {
        Path directory = Files.createTempDirectory(Files.createDirectories(data.resolve("backups")), "legacy-");
        Files.copy(data.resolve("config.yml"), directory.resolve("config.yml"));
        if (Files.exists(messages)) {
            Path folder = Files.createDirectory(directory.resolve("messages"));
            Files.copy(messages, folder.resolve(messages.getFileName()));
        }
        return directory;
    }

    private void install(Path portal, Map<Path, Path> pending, Path messages, Path backup) throws IOException {
        List<Path> created = new ArrayList<>();
        boolean languageSaved = false;
        try {
            if (Files.notExists(portal)) created.add(Files.createDirectory(portal));
            for (var entry : pending.entrySet()) {
                created.add(Files.move(entry.getValue(), entry.getKey()));
            }

            for (String key : List.of("status", "activation", "destination", "only-player", "help")) {
                lang.config.set(key, null);
            }
            lang.save();
            languageSaved = true;

            SECTIONS.forEach(key -> main.config.set(key, null));
            main.save();
        } catch (IOException | RuntimeException e) {
            for (int i = created.size() - 1; i >= 0; i--) Files.deleteIfExists(created.get(i));
            if (languageSaved) {
                Path original = backup.resolve("messages").resolve(messages.getFileName());
                if (Files.exists(original)) Files.copy(original, messages, StandardCopyOption.REPLACE_EXISTING);
                else Files.deleteIfExists(messages);
            }
            throw e;
        }
    }

    private YamlConfiguration preset(String id, PortalType type) {
        YamlConfiguration config = main.config;
        YamlConfiguration messages = lang.config;
        boolean denyActivation = !flag(config, "activation." + id, true);
        boolean denyEntry = !flag(config, "portals." + id, true);
        String path = "destinations." + id;
        if (config.contains(path) && !config.isConfigurationSection(path)) {
            throw new IllegalArgumentException("config.yml: Expected a section at " + path);
        }
        boolean redirect = flag(config, path + ".enabled", false);
        if (denyEntry && redirect) {
            plugin.getLogger().warning(id + ": deny-entry runs before redirect. Disable deny-entry to redirect players.");
        }

        String message = messages.getString("activation.can-not-activate.portals." + id, "");
        String title = messages.getString("status.can-not-use." + id + ".title", "");
        String subtitle = messages.getString("status.can-not-use." + id + ".subtitle", "");
        List<String> activate = new ArrayList<>();
        if (!message.isEmpty()) activate.add("message text:" + quote(message));
        activate.add("cancel-and-stop");

        List<String> enter = new ArrayList<>();
        if (!title.isEmpty() || !subtitle.isEmpty()) {
            enter.add("title" + (title.isEmpty() ? "" : " title:" + quote(title))
                    + (subtitle.isEmpty() ? "" : " subtitle:" + quote(subtitle)));
        }
        enter.add("cancel-and-stop");

        var preset = new YamlConfiguration();
        preset.options().width(Integer.MAX_VALUE);
        preset.set("type", type == PortalType.NETHER ? "NETHER" : "END");
        preset.set("actions.on-activate", List.of(
                group("deny-activate", denyActivation, "trueportals.except.portal." + id, activate)));
        preset.set("actions.on-enter", List.of(
                group("deny-entry", denyEntry, "trueportals.except.portal", enter),
                group("redirect", redirect, "trueportals.except.destination", List.of(destination(config, path, type, redirect)))));
        return preset;
    }

    private Map<String, Object> group(String id, boolean enabled, String bypassPermission, List<String> run) {
        Map<String, Object> group = new LinkedHashMap<>();
        group.put("id", id);
        group.put("enabled", enabled);
        group.put("bypass-permission", bypassPermission);
        group.put("run", run);
        return group;
    }

    private boolean flag(YamlConfiguration config, String path, boolean fallback) {
        if (config.get(path, fallback) instanceof Boolean value) return value;
        throw new IllegalArgumentException("config.yml: " + path + " must be true or false");
    }

    private String destination(YamlConfiguration config, String path, PortalType type, boolean enabled) {
        String fallback = type == PortalType.NETHER ? "world_the_end" : "world_nether";
        Object world = config.get(path + ".world", enabled ? null : fallback);
        if (!(world instanceof String name) || name.isBlank()) {
            throw new IllegalArgumentException("config.yml: Expected a world name at " + path + ".world");
        }

        Object coords = config.get(path + ".coords", enabled ? null : List.of(0, 0, 0, 0, 0));
        if (!(coords instanceof List<?> values) || values.size() != 5) {
            throw new IllegalArgumentException("config.yml: " + path + ".coords must contain [x, y, z, yaw, pitch]");
        }
        StringBuilder line = new StringBuilder("destination world:").append(quote(name));
        List<String> keys = List.of("x", "y", "z", "yaw", "pitch");
        for (int i = 0; i < keys.size(); i++) {
            if (!(values.get(i) instanceof Number number) || !Double.isFinite(number.doubleValue())) {
                throw new IllegalArgumentException("config.yml: Invalid number at " + path + ".coords[" + i + "]");
            }
            line.append(" ").append(keys.get(i)).append(":").append(number);
        }
        return line.toString();
    }

    private String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
